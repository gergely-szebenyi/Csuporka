package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import kotlin.uuid.Uuid

interface UserRepository {

    fun findById(id: Uuid): User?

    fun findByProviderIdentity(provider: AuthProvider, providerUserId: String): User?

    /**
     * Inserts a new user, or moves an existing one with the same ID to the user's household and
     * changes nothing else. Fails with Spring's
     * `DataIntegrityViolationException` when the provider identity is taken or the household
     * does not exist.
     */
    fun save(user: User): User

    /**
     * Replaces the name and email address; `null` leaves the stored value. The household is not
     * touched, so a move that happens at the same time is not undone.
     */
    fun updateProfile(id: Uuid, name: String?, email: String?)
}
