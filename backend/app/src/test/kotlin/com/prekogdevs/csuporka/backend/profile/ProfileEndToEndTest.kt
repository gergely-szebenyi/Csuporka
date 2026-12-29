package com.prekogdevs.csuporka.backend.profile

import com.prekogdevs.csuporka.backend.EndToEndTest
import com.prekogdevs.csuporka.backend.anonymousClient
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.common.test.bearer
import com.prekogdevs.csuporka.backend.identity.test.IdentityFixtures
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.backend.probe.expectProblem
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.profile.ProfilePaths
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.client.RestTestClient
import tools.jackson.databind.json.JsonMapper
import kotlin.uuid.Uuid

/** The profile (`domain-user`) over real HTTP, from sign-in to reading it. */
@EndToEndTest
class ProfileEndToEndTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var provider: TestProviderTokens

    @Autowired
    private lateinit var identity: IdentityFixtures

    @Autowired
    private lateinit var tokens: AccessTokenIssuer

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private lateinit var client: RestTestClient

    @BeforeEach
    fun setUp() {
        client = anonymousClient(port)
    }

    @Test
    fun `everyone sees the name, email and provider they signed in with`() {
        val google = signIn("GOOGLE", provider.google(Uuid.random().toString()), name = null)
        val apple = signIn(
            "APPLE",
            provider.apple(Uuid.random().toString(), email = "abc123@privaterelay.appleid.com"),
            name = "Almás Aranka",
        )

        expectProfile(google, """{"name":"Teszt Elek","email":"teszt.elek@example.com","provider":"GOOGLE"}""")
        expectProfile(
            apple,
            """{"name":"Almás Aranka","email":"abc123@privaterelay.appleid.com","provider":"APPLE"}""",
        )
    }

    @Test
    fun `unknown values are null`() {
        expectProfile(
            tokens.issue(identity.user().id, Uuid.random()),
            """{"name":null,"email":null,"provider":"GOOGLE"}""",
        )
    }

    @Test
    fun `the profile needs a token`() {
        client.get().uri(ProfilePaths.PROFILE).exchange().expectProblem(ErrorCode.UNAUTHENTICATED)
    }

    private fun expectProfile(accessToken: String, json: String) {
        client.get().uri(ProfilePaths.PROFILE).bearer(accessToken).exchange()
            .expectStatus().isOk
            .expectBody().json(json, JsonCompareMode.STRICT)
    }

    private fun signIn(providerName: String, idToken: String, name: String?): String {
        val request = mapOf("provider" to providerName, "idToken" to idToken, "nonce" to NONCE, "name" to name)
        val body = client.post().uri(AuthPaths.SIGN_IN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(jsonMapper.writeValueAsString(request))
            .exchange()
            .expectStatus().isOk
            .returnResult(String::class.java).responseBody
        return jsonMapper.readTree(checkNotNull(body))["accessToken"].asString()
    }
}
