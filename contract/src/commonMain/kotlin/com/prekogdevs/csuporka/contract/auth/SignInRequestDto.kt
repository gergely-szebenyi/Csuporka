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
 * @property name the name Apple gave the app at this sign-in, otherwise `null`. Google's name comes
 *   from [idToken]; a name sent with it is ignored.
 */
@Serializable
public data class SignInRequestDto(
    val provider: AuthProvider,
    val idToken: String,
    val nonce: String,
    val name: String?,
)
