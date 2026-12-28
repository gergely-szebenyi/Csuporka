package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SpringDataHouseholdRepository : JpaRepository<HouseholdEntity, UUID>

interface SpringDataUserRepository : JpaRepository<UserEntity, UUID> {

    fun findByProviderAndProviderUserId(provider: AuthProvider, providerUserId: String): UserEntity?
}
