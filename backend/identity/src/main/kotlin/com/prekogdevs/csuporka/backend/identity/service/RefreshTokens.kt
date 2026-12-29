package com.prekogdevs.csuporka.backend.identity.service

import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.io.encoding.Base64

/** Refresh tokens: random text for the app, of which only the hash is stored. */
object RefreshTokens {

    private const val TOKEN_BYTES = 32
    private val random = SecureRandom()
    private val encoding = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)

    fun generate(): String = encoding.encode(ByteArray(TOKEN_BYTES).also(random::nextBytes))

    /** SHA-256 as lowercase hex. The token is random, so it needs no salt and no slow hash. */
    fun hash(token: String): String =
        MessageDigest.getInstance("SHA-256").digest(token.encodeToByteArray()).toHexString()
}
