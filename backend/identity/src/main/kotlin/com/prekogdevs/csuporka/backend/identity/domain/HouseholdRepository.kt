package com.prekogdevs.csuporka.backend.identity.domain

import kotlin.uuid.Uuid

interface HouseholdRepository {

    fun findById(id: Uuid): Household?

    /** Inserts a new household or updates an existing one with the same ID. */
    fun save(household: Household): Household
}
