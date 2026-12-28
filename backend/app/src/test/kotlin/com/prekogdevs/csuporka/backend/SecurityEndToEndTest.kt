package com.prekogdevs.csuporka.backend

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsOnly
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.common.test.bearer
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import com.prekogdevs.csuporka.backend.probe.expectProblem
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64
import kotlin.uuid.Uuid

/** Access tokens and route protection (`api-auth-tokens`, `backend-security`) over real HTTP. */
@EndToEndTest
@ExtendWith(OutputCaptureExtension::class)
class SecurityEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var identity: IdentityFixtures

    @Autowired
    private lateinit var tokens: AccessTokenIssuer

    @Autowired
    private lateinit var clock: MutableClock

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private lateinit var client: RestTestClient

    private val now = Instant.parse("2026-12-28T10:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.set(now)
        client = anonymousClient(port)
    }

    @Test
    fun `a valid token reaches the endpoint as its user, household and session`() {
        val user = identity.user()
        val sessionId = Uuid.random()

        client.get().uri(ME).bearer(tokens.issue(user.id, sessionId))
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .json(
                """{"userId":"${user.id}","householdId":"${user.householdId}","sessionId":"$sessionId"}""",
                JsonCompareMode.STRICT,
            )
    }

    @Test
    fun `an issued token holds exactly sub, sid, iat and exp, 15 minutes apart`() {
        val userId = Uuid.random()
        val sessionId = Uuid.random()

        val payload = jsonMapper.readTree(
            Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT).decode(tokens.issue(userId, sessionId).split(".")[1]),
        )

        assertThat(payload.propertyNames().toSet()).containsOnly("sub", "sid", "iat", "exp")
        assertThat(payload["sub"].asString()).isEqualTo(userId.toString())
        assertThat(payload["sid"].asString()).isEqualTo(sessionId.toString())
        assertThat(payload["iat"].asLong()).isEqualTo(now.epochSecond)
        assertThat(payload["exp"].asLong() - payload["iat"].asLong()).isEqualTo(900L)
    }

    @Test
    fun `a request without a token gets 401 UNAUTHENTICATED with a bare Bearer challenge`() {
        client.get().uri(ME).exchange()
            .expectHeader().valueEquals(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
            .expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a value that is not a JWT gets 401`() {
        client.get().uri(ME).bearer("abc").exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a token signed with another key gets 401`() {
        val token = handcrafted("HS256", "HmacSHA256", OTHER_KEY, claims(identity.user().id))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `an unsigned token gets 401`() {
        val header = encode("""{"alg":"none","typ":"JWT"}""")
        val token = "$header.${encode(claims(identity.user().id))}."

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a token signed with the right key but another algorithm gets 401`() {
        val token = handcrafted("HS512", "HmacSHA512", TEST_KEY, claims(identity.user().id))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a correctly signed token without a session claim gets 401`() {
        val token = handcrafted("HS256", "HmacSHA256", TEST_KEY, claims(identity.user().id, sid = null))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a correctly signed token whose subject is not a UUID gets 401`() {
        val token = handcrafted("HS256", "HmacSHA256", TEST_KEY, claims(sub = "alice"))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `the correctly built token itself is accepted, so the forgeries above fail for their flaw`() {
        val token = handcrafted("HS256", "HmacSHA256", TEST_KEY, claims(identity.user().id))

        client.get().uri(ME).bearer(token).exchange().expectStatus().isOk
    }

    @Test
    fun `a token sent only as a query parameter gets 401`() {
        val token = tokens.issue(identity.user().id, Uuid.random())

        client.get().uri("$ME?access_token=$token").exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `a token is accepted after 14 minutes`() {
        val token = tokens.issue(identity.user().id, Uuid.random())
        clock.advanceBy(Duration.ofMinutes(14))

        client.get().uri(ME).bearer(token).exchange().expectStatus().isOk
    }

    @Test
    fun `a token is rejected after 15 minutes and 1 second, with no clock tolerance`() {
        val token = tokens.issue(identity.user().id, Uuid.random())
        clock.advanceBy(Duration.ofMinutes(15).plusSeconds(1))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `an expired token and a forged token get the same answer`() {
        val user = identity.user()
        val expired = tokens.issue(user.id, Uuid.random())
        val forged = handcrafted("HS256", "HmacSHA256", OTHER_KEY, claims(user.id))
        clock.advanceBy(Duration.ofMinutes(16))

        listOf(expired, forged).forEach { token ->
            client.get().uri(ME).bearer(token).exchange()
                .expectHeader().valueEquals(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .expectProblem(ErrorCode.UNAUTHENTICATED)
        }
    }

    @Test
    fun `a token of a deleted user gets 401 at once`() {
        val user = identity.user()
        val token = tokens.issue(user.id, Uuid.random())
        client.get().uri(ME).bearer(token).exchange().expectStatus().isOk

        jdbc.update("DELETE FROM identity.users WHERE id = ?", UUID.fromString(user.id.toString()))

        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `the next request after joining another household acts on the new household with the old token`() {
        val user = identity.user()
        val token = tokens.issue(user.id, Uuid.random())
        val joined = identity.household(name = "Közös")

        identity.move(user, joined)

        client.get().uri(ME).bearer(token).exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.householdId").isEqualTo(joined.id.toString())
    }

    @Test
    fun `an unknown API path without a token gets 401, not 404`() {
        client.get().uri("/api/nothing-here").exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    @Test
    fun `an undefined path outside the API gets 404 even with a forged token`() {
        client.get().uri("/foo").bearer("abc").exchange().expectProblem(ErrorCode.ROUTE_NOT_FOUND)
    }

    @Test
    fun `sign-in and refresh ignore a forged token`() {
        listOf(AuthPaths.SIGN_IN, AuthPaths.REFRESH).forEach { path ->
            client.post().uri(path).bearer("abc")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{}")
                .exchange()
                .expectStatus().value { assertThat(it).isNotEqualTo(401) }
        }
    }

    @Test
    fun `the health check ignores a forged token`() {
        client.get().uri("/actuator/health").bearer("abc").exchange()
            .expectStatus().isOk
            .expectBody().json("""{"status":"UP"}""", JsonCompareMode.STRICT)
    }

    @Test
    fun `a failure while checking the token is a 500 without details, logged without the token`(
        output: CapturedOutput,
    ) {
        val token = tokens.issue(FailingLookupConfig.FAILING_USER_ID, Uuid.random())

        val body = client.get().uri(ME).bearer(token).exchange()
            .expectStatus().isEqualTo(500)
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody(String::class.java)
            .returnResult()
            .responseBody!!

        assertThat(body).doesNotContain("SELECT")
        assertThat(body).doesNotContain("db.internal")
        assertThat(body).doesNotContain("IllegalStateException")
        client.get().uri(ME).bearer(token).exchange().expectProblem(ErrorCode.INTERNAL_ERROR)
        assertThat(output.all).contains("ERROR")
        assertThat(output.all).contains("Simulated failure")
        assertThat(output.all).doesNotContain(token)
    }

    @Test
    fun `a 401 writes no log line`(output: CapturedOutput) {
        client.get().uri("/actuator/health").exchange().expectStatus().isOk
        val before = output.all.length

        client.get().uri(ME).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
        client.get().uri(ME).bearer("abc").exchange().expectProblem(ErrorCode.UNAUTHENTICATED)

        assertThat(output.all.substring(before)).doesNotContain("WARN")
        assertThat(output.all.substring(before)).doesNotContain("ERROR")
    }

    private fun claims(sub: Any?, sid: Uuid? = Uuid.random()): String {
        val parts = buildList {
            if (sub != null) add(""""sub":"$sub"""")
            if (sid != null) add(""""sid":"$sid"""")
            add(""""iat":${now.epochSecond}""")
            add(""""exp":${now.plusSeconds(900).epochSecond}""")
        }
        return parts.joinToString(",", "{", "}")
    }

    /** A JWT built by hand, so a test can get every detail wrong on purpose. */
    private fun handcrafted(alg: String, macAlgorithm: String, key: ByteArray, claims: String): String {
        val signingInput = "${encode("""{"alg":"$alg","typ":"JWT"}""")}.${encode(claims)}"
        val mac = Mac.getInstance(macAlgorithm).apply { init(SecretKeySpec(key, macAlgorithm)) }
        return "$signingInput.${Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT).encode(mac.doFinal(signingInput.toByteArray()))}"
    }

    private fun encode(json: String) =
        Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT).encode(json.toByteArray())

    private companion object {
        const val ME = "/api/probe/me"
        val TEST_KEY: ByteArray = Base64.decode(TEST_ACCESS_TOKEN_KEY)
        val OTHER_KEY: ByteArray = "another-key-of-thirty-two-bytes!".toByteArray()
    }
}
