package com.prekogdevs.csuporka.backend.identity.service

import com.prekogdevs.csuporka.backend.common.security.CurrentHouseholdLookup
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import org.springframework.stereotype.Service
import kotlin.uuid.Uuid

/** The household a user belongs to right now, read on every authenticated request. */
@Service
class UserHouseholdLookup(
    private val users: UserRepository,
) : CurrentHouseholdLookup {

    override fun currentHouseholdOf(userId: Uuid): Uuid? = users.findById(userId)?.householdId
}
