package com.prekogdevs.csuporka.backend.common.security

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtClaimValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtTimestampValidator
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.time.Clock
import java.time.Duration
import kotlin.uuid.Uuid

/** Signs and checks access tokens: HS256 only, expiry with zero clock skew, `sub` and `sid` as UUIDs. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AccessTokenProperties::class)
class AccessTokenConfig {

    @Bean
    fun accessTokenEncoder(properties: AccessTokenProperties): JwtEncoder =
        NimbusJwtEncoder(ImmutableSecret<SecurityContext>(properties.signingKey))

    @Bean
    fun accessTokenDecoder(properties: AccessTokenProperties, clock: Clock): JwtDecoder =
        NimbusJwtDecoder.withSecretKey(properties.signingKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
            .apply {
                setJwtValidator(
                    DelegatingOAuth2TokenValidator(
                        JwtTimestampValidator(Duration.ZERO).apply { setClock(clock) },
                        uuidClaim(AccessTokenClaims.USER),
                        uuidClaim(AccessTokenClaims.SESSION),
                    ),
                )
            }

    private fun uuidClaim(name: String) = JwtClaimValidator<Any>(name) { value: Any? ->
        value is String && Uuid.parseOrNull(value) != null
    }
}

/** The claim names of an access token. */
object AccessTokenClaims {
    const val USER = "sub"
    const val SESSION = "sid"
}
