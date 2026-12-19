package com.prekogdevs.csuporka.contract.auth

import kotlinx.serialization.Serializable

/**
 * The body of a sign-in request. Checked with [validateSignIn].
 *
 * @property provider the provider that issued [idToken].
 * @property idToken the ID token the provider gave the app.
 * @property nonce the raw nonce the app created for this sign-in. The provider was given its hash,
 *   as `openspec/specs/contract/api-auth-tokens/spec.md`, requirement "Sign-in is bound to a
 *   nonce", defines.
 */
@Serializable
public data class SignInRequestDto(
    val provider: AuthProvider,
    val idToken: String,
    val nonce: String,
)
