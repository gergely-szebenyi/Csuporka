package com.prekogdevs.csuporka.backend.identity.test

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jose.jwk.source.JWKSetUnavailableException
import com.nimbusds.jose.jwk.source.JWKSource
import com.nimbusds.jose.proc.SecurityContext
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import com.prekogdevs.csuporka.backend.identity.infra.provider.ProviderKeySources
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.security.MessageDigest
import java.time.Clock
import java.time.Instant
import java.util.Date

/**
 * Stands in for Google and Apple: really signed ID tokens, and the public keys to check them with.
 * No test talks to the real providers.
 */
class TestProviderTokens(private val clock: Clock) {

    /** `false`: getting the keys fails, as when the provider does not answer. */
    @Volatile
    var keysAvailable: Boolean = true

    val keySources = ProviderKeySources(google = published(GOOGLE_KEY), apple = published(APPLE_KEY))

    /** A valid Google token for the raw nonce [NONCE], unless a parameter says otherwise. */
    fun google(
        subject: String? = "google-user",
        audience: String = GOOGLE_CLIENT_ID,
        issuer: String = "https://accounts.google.com",
        nonce: String? = sha256Hex(NONCE),
        expiresAt: Instant? = clock.instant().plusSeconds(3600),
        key: RSAKey = GOOGLE_KEY,
        algorithm: JWSAlgorithm = JWSAlgorithm.RS256,
        name: Any? = NAME,
        email: Any? = EMAIL,
    ): String = signed(subject, audience, issuer, nonce, expiresAt, key, algorithm, name, email)

    /** A valid Apple token for the raw nonce [NONCE], unless a parameter says otherwise. */
    fun apple(
        subject: String? = "apple-user",
        audience: String = APPLE_CLIENT_ID,
        issuer: String = "https://appleid.apple.com",
        nonce: String? = sha256Hex(NONCE),
        expiresAt: Instant? = clock.instant().plusSeconds(600),
        key: RSAKey = APPLE_KEY,
        name: Any? = null,
        email: Any? = EMAIL,
    ): String = signed(subject, audience, issuer, nonce, expiresAt, key, JWSAlgorithm.RS256, name, email)

    private fun signed(
        subject: String?,
        audience: String,
        issuer: String,
        nonce: String?,
        expiresAt: Instant?,
        key: RSAKey,
        algorithm: JWSAlgorithm,
        name: Any?,
        email: Any?,
    ): String {
        val claims = JWTClaimsSet.Builder()
            .subject(subject)
            .audience(audience)
            .issuer(issuer)
            .issueTime(Date.from((expiresAt ?: clock.instant()).minusSeconds(3600)))
            .expirationTime(expiresAt?.let(Date::from))
            .claim("nonce", nonce)
            .claim("name", name)
            .claim("email", email)
            .build()
        return SignedJWT(JWSHeader.Builder(algorithm).keyID(key.keyID).build(), claims)
            .apply { sign(RSASSASigner(key)) }
            .serialize()
    }

    private fun published(key: RSAKey): JWKSource<SecurityContext> {
        val keys = JWKSet(key.toPublicJWK())
        return JWKSource { selector, _ ->
            if (!keysAvailable) throw JWKSetUnavailableException("Simulated outage")
            selector.select(keys)
        }
    }

    companion object {
        const val NONCE = "abc"
        const val NAME = "Teszt Elek"
        const val EMAIL = "teszt.elek@example.com"
        const val GOOGLE_CLIENT_ID = "test-google-android"
        const val OTHER_GOOGLE_CLIENT_ID = "test-google-ios"
        const val APPLE_CLIENT_ID = "test-apple-ios"

        private val GOOGLE_KEY: RSAKey = newKey("google-key")
        private val APPLE_KEY: RSAKey = newKey("apple-key")

        fun newKey(id: String): RSAKey = RSAKeyGenerator(2048).keyID(id).generate()

        fun sha256Hex(text: String): String =
            MessageDigest.getInstance("SHA-256").digest(text.encodeToByteArray()).toHexString()
    }
}

/** Replaces the providers' published keys with those of [TestProviderTokens]. */
@TestConfiguration(proxyBeanMethods = false)
class TestProviderTokensConfig {

    @Bean
    fun testProviderTokens(clock: Clock) = TestProviderTokens(clock)

    @Bean
    @Primary
    fun testProviderKeySources(tokens: TestProviderTokens): ProviderKeySources = tokens.keySources
}
