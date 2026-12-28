package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import kotlin.uuid.Uuid

interface UserRepository {

    fun findById(id: Uuid): User?

    fun findByProviderIdentity(provider: AuthProvider, providerUserId: String): User?

    /**
     * Inserts a new user or updates an existing one with the same ID. Fails with Spring's
     * `DataIntegrityViolationException` when the provider identity is taken or the household
     * does not exist.
     */
    fun save(user: User): User
}
