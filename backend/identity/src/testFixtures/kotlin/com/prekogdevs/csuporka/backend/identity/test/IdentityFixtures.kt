package com.prekogdevs.csuporka.backend.identity.test

import com.prekogdevs.csuporka.backend.identity.domain.Household
import com.prekogdevs.csuporka.backend.identity.domain.HouseholdRepository
import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import java.time.Clock
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid

/** Stores users and households for tests, through the real repositories. */
class IdentityFixtures(
    private val users: UserRepository,
    private val households: HouseholdRepository,
    private val clock: Clock,
) {

    /** A new user in a new personal household, with a random Google identity and no name or email. */
    fun user(): User = userIn(household(name = null))

    /** A new user in [household], with a random Google identity. */
    fun userIn(household: Household): User = users.save(
        User(
            id = Uuid.random(),
            provider = AuthProvider.GOOGLE,
            providerUserId = Uuid.random().toString(),
            householdId = household.id,
            createdAt = clock.instant().toKotlinInstant(),
            name = null,
            email = null,
        ),
    )

    fun household(name: String? = null): Household = households.save(
        Household(id = Uuid.random(), name = name, createdAt = clock.instant().toKotlinInstant()),
    )

    /** Moves a stored user to [household]. */
    fun move(user: User, household: Household): User = users.save(user.copy(householdId = household.id))
}

@TestConfiguration(proxyBeanMethods = false)
class IdentityFixturesConfig {

    @Bean
    fun identityFixtures(users: UserRepository, households: HouseholdRepository, clock: Clock) =
        IdentityFixtures(users, households, clock)
}
