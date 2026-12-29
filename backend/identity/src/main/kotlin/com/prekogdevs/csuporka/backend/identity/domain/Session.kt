package com.prekogdevs.csuporka.backend.identity.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One signed-in device of a user.
 *
 * @property expiresAt when the session's current refresh token expires.
 */
data class Session(
    val id: Uuid,
    val userId: Uuid,
    val createdAt: Instant,
    val expiresAt: Instant,
)
