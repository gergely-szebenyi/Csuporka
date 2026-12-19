package com.prekogdevs.csuporka.contract.auth

import kotlinx.serialization.Serializable

/**
 * The sign-in provider that issued an ID token. The constant's name is its key on the wire.
 */
@Serializable
public enum class AuthProvider {
    GOOGLE,
    APPLE,
}
