package com.prekogdevs.csuporka.backend.identity.infra.provider

import com.nimbusds.jose.jwk.source.JWKSource
import com.nimbusds.jose.jwk.source.JWKSourceBuilder
import com.nimbusds.jose.proc.SecurityContext
import com.nimbusds.jose.util.DefaultResourceRetriever
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.net.URI

/** Where the public keys come from that Google's and Apple's ID tokens are checked with. */
class ProviderKeySources(
    val google: JWKSource<SecurityContext>,
    val apple: JWKSource<SecurityContext>,
)

/**
 * The keys published at [address], downloaded when first needed, cached for 5 minutes and downloaded
 * again when a token names an unknown key; Nimbus limits how often.
 */
fun publishedKeys(address: URI): JWKSource<SecurityContext> =
    JWKSourceBuilder.create<SecurityContext>(
        address.toURL(),
        DefaultResourceRetriever(CONNECT_TIMEOUT_MILLIS, READ_TIMEOUT_MILLIS, JWKSourceBuilder.DEFAULT_HTTP_SIZE_LIMIT),
    ).build()

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AuthProperties::class)
class ProviderKeyConfig {

    @Bean
    fun providerKeySources() = ProviderKeySources(
        google = publishedKeys(URI("https://www.googleapis.com/oauth2/v3/certs")),
        apple = publishedKeys(URI("https://appleid.apple.com/auth/keys")),
    )
}

private const val CONNECT_TIMEOUT_MILLIS = 2_000
private const val READ_TIMEOUT_MILLIS = 5_000
