package com.prekogdevs.csuporka.backend.identity.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A household, the owner of all shared data.
 *
 * @property name `null` for a personal household; a shared household's name is 1–50 characters.
 */
data class Household(
    val id: Uuid,
    val name: String?,
    val createdAt: Instant,
)
