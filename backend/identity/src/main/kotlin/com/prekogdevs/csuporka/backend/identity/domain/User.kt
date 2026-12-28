package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A user account, identified by [provider] together with [providerUserId]. Every user belongs to
 * exactly one household. No email address or name is stored.
 */
data class User(
    val id: Uuid,
    val provider: AuthProvider,
    val providerUserId: String,
    val householdId: Uuid,
    val createdAt: Instant,
)
