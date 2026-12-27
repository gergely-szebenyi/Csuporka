package com.prekogdevs.csuporka.mobile.domain.household

/**
 * A household, as `openspec/specs/contract/domain-household/spec.md`, requirement "Only shared
 * households have a name", defines.
 */
sealed interface Household {
    val id: HouseholdId

    /** The household of a user who has not created or joined a shared one. It has no name. */
    data class Personal(override val id: HouseholdId) : Household

    /** A household created to be shared. Its [name] is required. */
    data class Shared(override val id: HouseholdId, val name: String) : Household
}
