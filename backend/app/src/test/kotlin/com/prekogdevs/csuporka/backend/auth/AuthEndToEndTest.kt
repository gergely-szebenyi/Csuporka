package com.prekogdevs.csuporka.backend.auth

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.anonymousClient
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.common.test.bearer
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.backend.probe.expectProblem
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.profile.ProfilePaths
import com.prekogdevs.csuporka.contract.recipe.RecipePaths
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.time.Instant
import kotlin.uuid.Uuid

/** Sign-in, refresh and logout (`api-auth-tokens`, `backend-auth`) over real HTTP. */
@EndToEndTest
@ExtendWith(OutputCaptureExtension::class)
class AuthEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var provider: TestProviderTokens

    @Autowired
    private lateinit var clock: MutableClock

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private lateinit var client: RestTestClient

    /** A new person in every test; the database is shared. */
    private val person = Uuid.random().toString()

    @BeforeEach
    fun setUp() {
        clock.set(Instant.parse("2026-12-29T10:00:00Z"))
        client = anonymousClient(port)
    }

    @AfterEach
    fun restoreKeys() {
        provider.keysAvailable = true
    }

    @Test
    fun `signing in with Google or Apple gives tokens that open the API`() {
        listOf("GOOGLE" to provider.google(person), "APPLE" to provider.apple(person)).forEach { (name, idToken) ->
            val tokens = tokensOf(signIn(name, idToken))

            assertThat(tokens.keys).isEqualTo(setOf("accessToken", "refreshToken"))
            client.get().uri(RecipePaths.RECIPES).bearer(tokens.getValue("accessToken")).exchange()
                .expectStatus().isOk
                .expectBody().json("""{"recipes":[]}""")
        }
    }

    @Test
    fun `a rejected provider token is a 401 and creates nothing`() {
        signIn("GOOGLE", provider.google(person, audience = "other")).expectProblem(ErrorCode.INVALID_PROVIDER_TOKEN)
        signIn("GOOGLE", provider.google(person), nonce = "other").expectProblem(ErrorCode.INVALID_PROVIDER_TOKEN)
        signIn("GOOGLE", "abc").expectProblem(ErrorCode.INVALID_PROVIDER_TOKEN)

        assertThat(storedUsers()).isEqualTo(0)
    }

    @Test
    fun `unavailable provider keys are a 500, logged without the token`(output: CapturedOutput) {
        provider.keysAvailable = false
        val idToken = provider.google(person)

        signIn("GOOGLE", idToken).expectProblem(ErrorCode.INTERNAL_ERROR)

        assertThat(storedUsers()).isEqualTo(0)
        assertThat(output.all).contains("Unexpected failure")
        assertThat(output.all).doesNotContain(idToken)
    }

    @Test
    fun `blank fields and an unknown provider are 400`() {
        signIn("GOOGLE", " ", nonce = "").expectProblem(
            ErrorCode.VALIDATION_FAILED,
            """[{"field":"idToken","code":"REQUIRED","min":null,"max":null},""" +
                """{"field":"nonce","code":"REQUIRED","min":null,"max":null}]""",
        )
        refresh("").expectProblem(
            ErrorCode.VALIDATION_FAILED,
            """[{"field":"refreshToken","code":"REQUIRED","min":null,"max":null}]""",
        )
        signIn("FACEBOOK", "abc").expectProblem(ErrorCode.MALFORMED_REQUEST)
    }

    @Test
    fun `a refresh gives a working pair and uses up the old refresh token`() {
        val first = tokensOf(signIn("GOOGLE", provider.google(person)))
        clock.advanceBy(Duration.ofMinutes(16))
        client.get().uri(RecipePaths.RECIPES).bearer(first.getValue("accessToken")).exchange()
            .expectProblem(ErrorCode.UNAUTHENTICATED)

        val second = tokensOf(refresh(first.getValue("refreshToken")))

        assertThat(second["refreshToken"]).isNotEqualTo(first["refreshToken"])
        client.get().uri(RecipePaths.RECIPES).bearer(second.getValue("accessToken")).exchange().expectStatus().isOk
        refresh(first.getValue("refreshToken")).expectProblem(ErrorCode.INVALID_REFRESH_TOKEN)
        // The reuse has ended the session although its answer was an error.
        refresh(second.getValue("refreshToken")).expectProblem(ErrorCode.INVALID_REFRESH_TOKEN)
    }

    @Test
    fun `sign-in and refresh work with an expired access token in the header`() {
        val expired = tokensOf(signIn("GOOGLE", provider.google(person)))
        clock.advanceBy(Duration.ofMinutes(20))

        val again = tokensOf(signIn("GOOGLE", provider.google(person), bearer = expired.getValue("accessToken")))
        post(AuthPaths.REFRESH, mapOf("refreshToken" to again.getValue("refreshToken")), expired["accessToken"])
            .expectStatus().isOk
    }

    @Test
    fun `logout ends the session, can be repeated and leaves the access token working`() {
        val phone = tokensOf(signIn("GOOGLE", provider.google(person)))
        val tablet = tokensOf(signIn("GOOGLE", provider.google(person)))
        val accessToken = phone.getValue("accessToken")

        repeat(2) {
            client.post().uri(AuthPaths.LOGOUT).bearer(accessToken).exchange()
                .expectStatus().isNoContent
                .expectBody().isEmpty
        }

        refresh(phone.getValue("refreshToken")).expectProblem(ErrorCode.INVALID_REFRESH_TOKEN)
        client.get().uri(RecipePaths.RECIPES).bearer(accessToken).exchange().expectStatus().isOk
        refresh(tablet.getValue("refreshToken")).expectStatus().isOk
    }

    @Test
    fun `logout without a token is a 401`() {
        client.post().uri(AuthPaths.LOGOUT).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `no token, name or email address reaches the log`(output: CapturedOutput) {
        val idToken = provider.google(person)
        val first = tokensOf(signIn("GOOGLE", idToken))
        signIn("APPLE", provider.apple(person), name = "Almás Aranka").expectStatus().isOk
        client.get().uri(ProfilePaths.PROFILE).bearer(first.getValue("accessToken")).exchange().expectStatus().isOk
        val second = tokensOf(refresh(first.getValue("refreshToken")))
        refresh(first.getValue("refreshToken")).expectProblem(ErrorCode.INVALID_REFRESH_TOKEN)

        (listOf(idToken, TestProviderTokens.EMAIL, TestProviderTokens.NAME, "Almás Aranka") + first.values + second.values).forEach {
            assertThat(output.all).doesNotContain(it)
        }
    }

    private fun signIn(
        providerName: String,
        idToken: String,
        nonce: String = NONCE,
        bearer: String? = null,
        name: String? = null,
    ) = post(
        AuthPaths.SIGN_IN,
        mapOf("provider" to providerName, "idToken" to idToken, "nonce" to nonce, "name" to name),
        bearer,
    )

    private fun refresh(refreshToken: String) = post(AuthPaths.REFRESH, mapOf("refreshToken" to refreshToken))

    private fun post(path: String, body: Map<String, String?>, bearer: String? = null): RestTestClient.ResponseSpec {
        val request = client.post().uri(path)
        if (bearer != null) request.header("Authorization", "Bearer $bearer")
        return request.contentType(MediaType.APPLICATION_JSON).body(jsonMapper.writeValueAsString(body)).exchange()
    }

    private fun tokensOf(response: RestTestClient.ResponseSpec): Map<String, String> {
        val body = response.expectStatus().isOk.returnResult(String::class.java).responseBody
        return jsonMapper.readTree(checkNotNull(body)).properties().associate { (name, value) -> name to value.asString() }
    }

    private fun storedUsers(): Int = jdbc.queryForObject(
        "SELECT count(*) FROM identity.users WHERE provider_user_id = ?",
        Int::class.java,
        person,
    )!!
}
