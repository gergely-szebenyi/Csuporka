package com.prekogdevs.csuporka.backend.common.security

import org.springframework.boot.context.properties.ConfigurationProperties
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64

/**
 * The access-token signing key, Base64-encoded, from `csuporka.security.access-token-key`
 * (`ACCESS_TOKEN_KEY` on the servers). A key that is not Base64 or shorter than 32 bytes stops the
 * app at startup.
 */
@ConfigurationProperties(prefix = "csuporka.security")
class AccessTokenProperties(accessTokenKey: String) {

    val signingKey: SecretKey

    init {
        val bytes = try {
            Base64.decode(accessTokenKey.trim())
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("csuporka.security.access-token-key is not valid Base64")
        }
        require(bytes.size >= MIN_KEY_BYTES) {
            "csuporka.security.access-token-key must decode to at least $MIN_KEY_BYTES bytes"
        }
        signingKey = SecretKeySpec(bytes, "HmacSHA256")
    }

    private companion object {
        const val MIN_KEY_BYTES = 32
    }
}
