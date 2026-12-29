package com.prekogdevs.csuporka.backend.identity.infra.provider

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.PlainJWT
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.identity.domain.ProviderUser
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.contract.auth.AuthProvider.APPLE
import com.prekogdevs.csuporka.contract.auth.AuthProvider.GOOGLE
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jwt.JwtException
import java.time.Instant
import java.util.Date

/** Every check on a provider token, with really signed tokens. */
class JwtProviderTokenVerifierTest {

    // Far from the real time: a check that used the system clock would fail these tests.
    private val now = Instant.parse("2031-05-01T10:00:00Z")
    private val clock = MutableClock(now)
    private val tokens = TestProviderTokens(clock)
    private val verifier = JwtProviderTokenVerifier(
        tokens.keySources,
        AuthProperties(
            listOf(TestProviderTokens.GOOGLE_CLIENT_ID, TestProviderTokens.OTHER_GOOGLE_CLIENT_ID),
            listOf(TestProviderTokens.APPLE_CLIENT_ID),
        ),
        clock,
    )

    @Test
    fun `valid tokens give the provider's user ID`() {
        assertThat(verifier.verify(GOOGLE, tokens.google(subject = "123"), NONCE)?.id).isEqualTo("123")
        assertThat(verifier.verify(APPLE, tokens.apple(subject = "001.abc"), NONCE)?.id).isEqualTo("001.abc")
    }

    @Test
    fun `the name comes from Google's token only, the email from both`() {
        assertThat(verifier.verify(GOOGLE, tokens.google(), NONCE))
            .isEqualTo(ProviderUser("google-user", TestProviderTokens.NAME, TestProviderTokens.EMAIL))
        assertThat(verifier.verify(APPLE, tokens.apple(name = "Valaki"), NONCE))
            .isEqualTo(ProviderUser("apple-user", null, TestProviderTokens.EMAIL))
    }

    @Test
    fun `a missing name or email, or one that is no text, does not reject the token`() {
        listOf(null, 5, listOf("a")).forEach { value ->
            assertThat(verifier.verify(GOOGLE, tokens.google(name = value, email = value), NONCE))
                .isEqualTo(ProviderUser("google-user", null, null))
            assertThat(verifier.verify(APPLE, tokens.apple(email = value), NONCE))
                .isEqualTo(ProviderUser("apple-user", null, null))
        }
    }

    @Test
    fun `Google's second issuer form is accepted`() {
        assertThat(google(tokens.google(issuer = "accounts.google.com"))).isEqualTo("google-user")
    }

    @Test
    fun `another issuer is rejected`() {
        assertThat(google(tokens.google(issuer = "https://accounts.example.com"))).isNull()
        assertThat(google(tokens.google(issuer = "https://appleid.apple.com"))).isNull()
    }

    @Test
    fun `a token signed with an unpublished key is rejected`() {
        assertThat(google(tokens.google(key = TestProviderTokens.newKey("unknown")))).isNull()
        assertThat(google(tokens.google(key = TestProviderTokens.newKey("google-key")))).isNull()
    }

    @Test
    fun `the other provider's token is rejected`() {
        assertThat(verifier.verify(APPLE, tokens.google(), NONCE)).isNull()
        assertThat(verifier.verify(GOOGLE, tokens.apple(), NONCE)).isNull()
    }

    @Test
    fun `an unsigned token is rejected`() {
        val claims = JWTClaimsSet.Builder()
            .subject("google-user")
            .audience(TestProviderTokens.GOOGLE_CLIENT_ID)
            .issuer("https://accounts.google.com")
            .expirationTime(Date.from(now.plusSeconds(3600)))
            .claim("nonce", TestProviderTokens.sha256Hex(NONCE))
            .build()

        assertThat(google(PlainJWT(claims).serialize())).isNull()
    }

    @Test
    fun `another algorithm with the right key is rejected`() {
        assertThat(google(tokens.google(algorithm = JWSAlgorithm.RS512))).isNull()
    }

    @Test
    fun `text that is no token is rejected`() {
        assertThat(google("abc")).isNull()
        assertThat(google("a.b.c")).isNull()
    }

    @Test
    fun `only tokens issued for one of our client IDs are accepted`() {
        assertThat(google(tokens.google(audience = "someone-elses-app"))).isNull()
        assertThat(google(tokens.google(audience = TestProviderTokens.APPLE_CLIENT_ID))).isNull()
        assertThat(google(tokens.google(audience = TestProviderTokens.OTHER_GOOGLE_CLIENT_ID))).isEqualTo("google-user")
    }

    @Test
    fun `a token without a subject is rejected`() {
        assertThat(google(tokens.google(subject = null))).isNull()
        assertThat(google(tokens.google(subject = ""))).isNull()
    }

    @Test
    fun `a token is accepted until 60 seconds after its expiry`() {
        assertThat(google(tokens.google(expiresAt = now.minusSeconds(30)))).isEqualTo("google-user")
        assertThat(google(tokens.google(expiresAt = now.minusSeconds(61)))).isNull()
        assertThat(google(tokens.google(expiresAt = now.minusSeconds(120)))).isNull()
    }

    @Test
    fun `a token without an expiry is rejected`() {
        assertThat(google(tokens.google(expiresAt = null))).isNull()
    }

    @Test
    fun `the token's nonce must be the hash of the sent one`() {
        val hashOfAbc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        assertThat(verifier.verify(GOOGLE, tokens.google(nonce = hashOfAbc), "abc")?.id).isEqualTo("google-user")
        assertThat(verifier.verify(GOOGLE, tokens.google(nonce = hashOfAbc), "abd")).isNull()
        assertThat(verifier.verify(GOOGLE, tokens.google(nonce = "abc"), "abc")).isNull()
        assertThat(verifier.verify(GOOGLE, tokens.google(nonce = null), "abc")).isNull()
    }

    @Test
    fun `unavailable keys are a failure, not a rejection`() {
        tokens.keysAvailable = false

        assertFailure { google(tokens.google()) }.isInstanceOf<JwtException>()
    }

    private fun google(token: String): String? = verifier.verify(GOOGLE, token, NONCE)?.id
}
