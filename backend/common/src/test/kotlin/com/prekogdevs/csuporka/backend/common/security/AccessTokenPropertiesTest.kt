package com.prekogdevs.csuporka.backend.common.security

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test
import kotlin.io.encoding.Base64

class AccessTokenPropertiesTest {

    @Test
    fun `a key of 32 bytes is accepted`() {
        val properties = AccessTokenProperties(Base64.encode(ByteArray(32) { it.toByte() }))

        assertThat(properties.signingKey.encoded.size).isEqualTo(32)
        assertThat(properties.signingKey.algorithm).isEqualTo("HmacSHA256")
    }

    @Test
    fun `a key of 31 bytes is rejected`() {
        assertFailure { AccessTokenProperties(Base64.encode(ByteArray(31))) }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("csuporka.security.access-token-key must decode to at least 32 bytes")
    }

    @Test
    fun `a key that is not Base64 is rejected`() {
        assertFailure { AccessTokenProperties("not base64 at all!") }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("csuporka.security.access-token-key is not valid Base64")
    }

    @Test
    fun `an empty key is rejected`() {
        assertFailure { AccessTokenProperties("") }.isInstanceOf<IllegalArgumentException>()
    }
}
