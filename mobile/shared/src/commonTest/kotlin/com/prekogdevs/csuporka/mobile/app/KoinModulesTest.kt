package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.config.Environment
import com.prekogdevs.csuporka.mobile.network.ApiClient
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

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

    @Test
    fun apiClientCallsTheBackendOfTheBuildsEnvironment() {
        val koin = startKoin { modules(appModules) }.koin

        val apiClient = koin.get<ApiClient>()

        assertTrue(apiClient.baseUrl.startsWith("http://"), apiClient.baseUrl)
        assertTrue(apiClient.baseUrl.endsWith(":8080"), apiClient.baseUrl)
    }
}
