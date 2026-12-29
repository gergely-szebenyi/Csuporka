package com.prekogdevs.csuporka.backend.identity.infra.provider

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.jwk.source.JWKSource
import com.nimbusds.jose.proc.JWSVerificationKeySelector
import com.nimbusds.jose.proc.SecurityContext
import com.nimbusds.jwt.proc.DefaultJWTProcessor
import com.prekogdevs.csuporka.backend.identity.domain.ProviderTokenVerifier
import com.prekogdevs.csuporka.backend.identity.domain.ProviderUser
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.jwt.BadJwtException
import org.springframework.security.oauth2.jwt.JwtClaimNames
import org.springframework.security.oauth2.jwt.JwtClaimValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.time.Clock
import java.time.Duration

/**
 * Checks Google and Apple ID tokens the same way: an RS256 signature by one of the provider's keys,
 * issuer, audience, expiry, subject and nonce.
 */
@Component
class JwtProviderTokenVerifier(
    keys: ProviderKeySources,
    properties: AuthProperties,
    private val clock: Clock,
) : ProviderTokenVerifier {

    // Not beans: the resource server must find only the access-token decoder.
    private val google = decoder(keys.google, GOOGLE_ISSUERS, properties.googleClientIds)
    private val apple = decoder(keys.apple, APPLE_ISSUERS, properties.appleClientIds)

    override fun verify(provider: AuthProvider, idToken: String, nonce: String): ProviderUser? {
        val decoder = when (provider) {
            AuthProvider.GOOGLE -> google
            AuthProvider.APPLE -> apple
        }
        val token = try {
            decoder.decode(idToken)
        } catch (_: BadJwtException) {
            return null
        }
        // Any other JwtException means that the token could not be checked, and is left alone.
        if (token.getClaimAsString("nonce") != sha256Hex(nonce)) return null
        return ProviderUser(
            id = token.subject ?: return null,
            name = when (provider) {
                AuthProvider.GOOGLE -> token.claims["name"] as? String
                AuthProvider.APPLE -> null
            },
            email = token.claims["email"] as? String,
        )
    }

    private fun decoder(
        keys: JWKSource<SecurityContext>,
        issuers: Set<String>,
        clientIds: Set<String>,
    ): JwtDecoder {
        val processor = DefaultJWTProcessor<SecurityContext>().apply {
            jwsKeySelector = JWSVerificationKeySelector(JWSAlgorithm.RS256, keys)
            // Nimbus would check the expiry with the system clock; the validators below do it.
            setJWTClaimsSetVerifier { _, _ -> }
        }
        return NimbusJwtDecoder(processor).apply {
            setJwtValidator(
                DelegatingOAuth2TokenValidator(
                    JwtTimestampValidator(CLOCK_TOLERANCE).apply {
                        setClock(clock)
                        setAllowEmptyExpiryClaim(false)
                    },
                    // As text: Google's second issuer is not a URL.
                    JwtClaimValidator<Any>(JwtClaimNames.ISS) { value: Any? -> value?.toString() in issuers },
                    JwtClaimValidator<Any>(JwtClaimNames.AUD) { value: Any? ->
                        value is Collection<*> && value.any { it in clientIds }
                    },
                    JwtClaimValidator<Any>(JwtClaimNames.SUB) { value: Any? -> value is String && value.isNotBlank() },
                ),
            )
        }
    }

    private fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.encodeToByteArray()).toHexString()

    private companion object {
        val GOOGLE_ISSUERS = setOf("https://accounts.google.com", "accounts.google.com")
        val APPLE_ISSUERS = setOf("https://appleid.apple.com")

        /** The provider's clock and ours may differ. */
        val CLOCK_TOLERANCE: Duration = Duration.ofSeconds(60)
    }
}
