package com.prekogdevs.csuporka.mobile.auth

import kotlin.uuid.Uuid

/** A new raw nonce for one sign-in: 244 random bits from the system's secure source. */
internal fun createNonce(): String = Uuid.random().toHexString() + Uuid.random().toHexString()

/**
 * The hash the provider is given, as `openspec/specs/contract/api-auth-tokens/spec.md`, requirement
 * "Sign-in is bound to a nonce", defines.
 */
internal fun hashNonce(nonce: String): String = sha256(nonce.encodeToByteArray()).toHexString()

internal expect fun sha256(bytes: ByteArray): ByteArray
