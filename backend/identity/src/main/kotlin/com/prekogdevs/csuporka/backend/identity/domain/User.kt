package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A user account, identified by [provider] together with [providerUserId]. Every user belongs to
 * exactly one household.
 *
 * @property name 1–100 characters, only for display; `null` when unknown.
 * @property email only for display, never an identifier; `null` when unknown.
 */
data class User(
    val id: Uuid,
    val provider: AuthProvider,
    val providerUserId: String,
    val householdId: Uuid,
    val createdAt: Instant,
    val name: String?,
    val email: String?,
) {
    /** Without the name and email address, so that no log can print them by accident. */
    override fun toString(): String = "User(id=$id)"
}
