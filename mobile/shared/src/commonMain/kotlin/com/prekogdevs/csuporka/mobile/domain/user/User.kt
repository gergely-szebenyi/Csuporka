package com.prekogdevs.csuporka.mobile.domain.user

import com.prekogdevs.csuporka.mobile.domain.household.HouseholdId

/**
 * A user of the app, as `openspec/specs/contract/domain-user/spec.md`, requirement "Every user
 * belongs to exactly one household", defines.
 *
 * @property householdId the household the user belongs to; a personal one until they create or
 *   join a shared one.
 */
data class User(val id: UserId, val householdId: HouseholdId)
