package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.backend.identity.domain.Household
import com.prekogdevs.csuporka.backend.identity.domain.Session
import com.prekogdevs.csuporka.backend.identity.domain.User
import java.time.temporal.ChronoUnit
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

internal fun HouseholdEntity.toDomain() = Household(
    id = id.toKotlinUuid(),
    name = name,
    createdAt = createdAt.toKotlinInstant(),
)

internal fun Household.toEntity() = HouseholdEntity(
    id = id.toJavaUuid(),
    name = name,
    createdAt = createdAt.toStoredInstant(),
)

internal fun UserEntity.toDomain() = User(
    id = id.toKotlinUuid(),
    provider = provider,
    providerUserId = providerUserId,
    householdId = householdId.toKotlinUuid(),
    createdAt = createdAt.toKotlinInstant(),
    name = name,
    email = email,
)

internal fun User.toEntity() = UserEntity(
    id = id.toJavaUuid(),
    provider = provider,
    providerUserId = providerUserId,
    householdId = householdId.toJavaUuid(),
    createdAt = createdAt.toStoredInstant(),
    name = name,
    email = email,
)

internal fun SessionEntity.toDomain() = Session(
    id = id.toKotlinUuid(),
    userId = userId.toKotlinUuid(),
    createdAt = createdAt.toKotlinInstant(),
    expiresAt = expiresAt.toKotlinInstant(),
)

internal fun Session.toEntity() = SessionEntity(
    id = id.toJavaUuid(),
    userId = userId.toJavaUuid(),
    createdAt = createdAt.toStoredInstant(),
    expiresAt = expiresAt.toStoredInstant(),
)

// timestamptz keeps microseconds; cut the rest so a saved value equals the one read back.
internal fun Instant.toStoredInstant(): java.time.Instant = toJavaInstant().truncatedTo(ChronoUnit.MICROS)
