package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.config.Environment
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KoinModulesTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun environmentIsLocalInABuildWithoutTheProperty() {
        val koin = startKoin { modules(appModules) }.koin

        val environment = koin.get<Environment>()

        assertEquals(
            Environment.LOCAL,
            environment,
            "The tests expect a build without csuporka.environment, but this build belongs to $environment.",
        )
    }
}
