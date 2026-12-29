package com.prekogdevs.csuporka.contract.profile

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import kotlinx.serialization.Serializable

/**
 * What the Profile screen shows about the signed-in user.
 *
 * @property name `null` when the provider gave none.
 * @property email `null` when the provider gave none; it may be Apple's relay address.
 * @property provider the provider the user signs in with.
 */
@Serializable
public data class ProfileDto(
    val name: String?,
    val email: String?,
    val provider: AuthProvider,
)
