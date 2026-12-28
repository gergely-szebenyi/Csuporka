package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.backend.identity.domain.Household
import com.prekogdevs.csuporka.backend.identity.domain.HouseholdRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

@Component
class JpaHouseholdRepository(
    private val households: SpringDataHouseholdRepository,
) : HouseholdRepository {

    @Transactional(readOnly = true)
    override fun findById(id: Uuid): Household? = households.findByIdOrNull(id.toJavaUuid())?.toDomain()

    @Transactional
    override fun save(household: Household): Household {
        val stored = households.findByIdOrNull(household.id.toJavaUuid())
        val entity = stored?.apply { name = household.name } ?: household.toEntity()
        return households.saveAndFlush(entity).toDomain()
    }
}
