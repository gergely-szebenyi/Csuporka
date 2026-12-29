package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

/** The provider identity and creation time never change. */
@Component
class JpaUserRepository(
    private val users: SpringDataUserRepository,
) : UserRepository {

    @Transactional(readOnly = true)
    override fun findById(id: Uuid): User? = users.findByIdOrNull(id.toJavaUuid())?.toDomain()

    @Transactional(readOnly = true)
    override fun findByProviderIdentity(provider: AuthProvider, providerUserId: String): User? =
        users.findByProviderAndProviderUserId(provider, providerUserId)?.toDomain()

    @Transactional
    override fun save(user: User): User {
        val stored = users.findByIdOrNull(user.id.toJavaUuid())
        val entity = stored?.apply { householdId = user.householdId.toJavaUuid() } ?: user.toEntity()
        return users.saveAndFlush(entity).toDomain()
    }

    @Transactional
    override fun updateProfile(id: Uuid, name: String?, email: String?) =
        users.updateProfile(id.toJavaUuid(), name, email)
}
