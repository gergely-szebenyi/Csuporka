package com.prekogdevs.csuporka.mobile.domain.user

/**
 * What the app shows about the signed-in user, as `openspec/specs/contract/domain-user/spec.md`,
 * requirement "The profile shows the signed-in user", defines.
 *
 * @property name `null` when the provider gave none.
 * @property email `null` when the provider gave none; it may be Apple's relay address.
 */
data class Profile(val name: String?, val email: String?, val provider: SignInProvider)

/** The provider a user signs in with. */
enum class SignInProvider { GOOGLE, APPLE }
