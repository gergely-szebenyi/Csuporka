package com.prekogdevs.csuporka.contract.auth

import kotlinx.serialization.Serializable

/**
 * The body of a refresh request. Checked with [validateRefresh].
 *
 * @property refreshToken the refresh token of the session to continue.
 */
@Serializable
public data class RefreshRequestDto(
    val refreshToken: String,
)
