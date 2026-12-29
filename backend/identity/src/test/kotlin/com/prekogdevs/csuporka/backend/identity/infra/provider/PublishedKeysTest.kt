package com.prekogdevs.csuporka.backend.identity.infra.provider

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.RSAKey
import com.sun.net.httpserver.HttpServer
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens
import com.prekogdevs.csuporka.backend.identity.test.TestProviderTokens.Companion.NONCE
import com.prekogdevs.csuporka.contract.auth.AuthProvider.GOOGLE
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jwt.JwtException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI

/** Downloading a provider's keys, from a local server in the provider's place. */
class PublishedKeysTest {

    private val firstKey = TestProviderTokens.newKey("first")
    private val secondKey = TestProviderTokens.newKey("second")

    @Volatile
    private var published: List<RSAKey> = listOf(firstKey)

    @Volatile
    private var status = 200

    @Volatile
    private var downloads = 0

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/keys") { exchange ->
            downloads++
            val body = JWKSet(published.map { it.toPublicJWK() }).toString().encodeToByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        start()
    }

    private val tokens = TestProviderTokens(MutableClock())
    private val verifier = verifierFor(URI("http://localhost:${server.address.port}/keys"))

    @AfterEach
    fun stopServer() = server.stop(0)

    @Test
    fun `the keys are downloaded once and reused`() {
        assertThat(verify(firstKey)).isEqualTo("google-user")
        assertThat(verify(firstKey)).isEqualTo("google-user")

        assertThat(downloads).isEqualTo(1)
    }

    @Test
    fun `a newly published key is picked up`() {
        assertThat(verify(firstKey)).isEqualTo("google-user")

        published = listOf(firstKey, secondKey)

        assertThat(verify(secondKey)).isEqualTo("google-user")
    }

    @Test
    fun `a key that is not published is a rejection`() {
        assertThat(verify(secondKey)).isNull()
    }

    @Test
    fun `an error answer is a failure, not a rejection`() {
        status = 503

        assertFailure { verify(firstKey) }.isInstanceOf<JwtException>()
    }

    @Test
    fun `no answer is a failure, not a rejection`() {
        server.stop(0)

        assertFailure { verify(firstKey) }.isInstanceOf<JwtException>()
    }

    private fun verify(key: RSAKey): String? = verifier.verify(GOOGLE, tokens.google(key = key), NONCE)?.id

    private fun verifierFor(address: URI) = JwtProviderTokenVerifier(
        ProviderKeySources(google = publishedKeys(address), apple = tokens.keySources.apple),
        AuthProperties(listOf(TestProviderTokens.GOOGLE_CLIENT_ID), listOf(TestProviderTokens.APPLE_CLIENT_ID)),
        MutableClock(),
    )
}
