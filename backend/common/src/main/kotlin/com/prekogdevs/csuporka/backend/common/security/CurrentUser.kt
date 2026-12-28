package com.prekogdevs.csuporka.backend.common.security

import kotlin.uuid.Uuid

/**
 * Who sends the request and on which household it acts. Controllers take it with
 * `@AuthenticationPrincipal`; the household is read from the database on every request.
 */
data class CurrentUser(
    val userId: Uuid,
    val householdId: Uuid,
    val sessionId: Uuid,
)

/** Finds a user's current household; `null` when the user no longer exists. */
fun interface CurrentHouseholdLookup {

    fun currentHouseholdOf(userId: Uuid): Uuid?
}
