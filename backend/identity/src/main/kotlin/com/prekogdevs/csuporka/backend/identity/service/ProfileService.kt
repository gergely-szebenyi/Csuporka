package com.prekogdevs.csuporka.backend.identity.service

import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import org.springframework.stereotype.Service
import kotlin.uuid.Uuid

/** What a user sees about themselves (`domain-user`, "The profile shows the signed-in user"). */
@Service
class ProfileService(
    private val users: UserRepository,
) {

    /** The token check has just found this user, so they are missing only if deleted since then. */
    fun profileOf(userId: Uuid): User = checkNotNull(users.findById(userId)) { "User $userId no longer exists" }
}
