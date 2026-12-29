package com.prekogdevs.csuporka.mobile.network

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.startsWith
import com.prekogdevs.csuporka.mobile.config.Environment
import kotlin.test.Test

class BaseUrlTest {

    @Test
    fun localUsesThePlatformsHostByDefault() {
        assertThat(baseUrl(Environment.LOCAL, localHost = "")).isEqualTo("http://$defaultLocalHost:8080")
    }

    @Test
    fun localUsesTheGivenHost() {
        assertThat(baseUrl(Environment.LOCAL, localHost = "my-mac.local")).isEqualTo("http://my-mac.local:8080")
    }

    @Test
    fun stagingAndProductionUseHttpsAndIgnoreTheLocalHost() {
        for (environment in listOf(Environment.STAGING, Environment.PRODUCTION)) {
            val url = baseUrl(environment, localHost = "my-mac.local")

            assertThat(url).startsWith("https://")
            assertThat(url).isEqualTo(baseUrl(environment, localHost = ""))
        }
    }
}
