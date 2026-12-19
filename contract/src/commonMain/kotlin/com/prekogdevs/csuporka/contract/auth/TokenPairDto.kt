package com.prekogdevs.csuporka.contract.auth

import kotlinx.serialization.Serializable

/**
 * The response of a successful sign-in or refresh.
 *
 * @property accessToken the token that authenticates every other request.
 * @property refreshToken the token that gets the next pair; the one sent with a refresh is used up.
 */
@Serializable
public data class TokenPairDto(
    val accessToken: String,
    val refreshToken: String,
)
