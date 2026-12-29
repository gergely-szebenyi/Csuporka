package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface SpringDataHouseholdRepository : JpaRepository<HouseholdEntity, UUID>

interface SpringDataUserRepository : JpaRepository<UserEntity, UUID> {

    fun findByProviderAndProviderUserId(provider: AuthProvider, providerUserId: String): UserEntity?

    @Modifying
    @Query("update UserEntity u set u.name = coalesce(:name, u.name), u.email = coalesce(:email, u.email) where u.id = :id")
    fun updateProfile(id: UUID, name: String?, email: String?)
}
