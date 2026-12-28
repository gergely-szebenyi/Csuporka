package com.prekogdevs.csuporka.backend

import com.prekogdevs.csuporka.backend.common.security.CurrentHouseholdLookup
import com.prekogdevs.csuporka.backend.identity.service.UserHouseholdLookup
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import kotlin.uuid.Uuid

/**
 * The real household lookup, except that it fails unexpectedly for [FAILING_USER_ID], so a test
 * can provoke a failure during the token check without its own context.
 */
@TestConfiguration(proxyBeanMethods = false)
class FailingLookupConfig {

    @Bean
    @Primary
    fun failingForOneUser(real: UserHouseholdLookup) = CurrentHouseholdLookup { userId ->
        check(userId != FAILING_USER_ID) { "Simulated failure: SELECT * FROM identity.users at db.internal:5432" }
        real.currentHouseholdOf(userId)
    }

    companion object {
        val FAILING_USER_ID: Uuid = Uuid.parse("00000000-0000-4000-8000-00000000dead")
    }
}
