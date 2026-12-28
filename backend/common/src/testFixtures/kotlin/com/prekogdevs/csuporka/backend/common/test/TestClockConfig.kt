package com.prekogdevs.csuporka.backend.common.test

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

/** Replaces the app's `Clock` with a [MutableClock] that tests can move. */
@TestConfiguration(proxyBeanMethods = false)
class TestClockConfig {

    @Bean
    @Primary
    fun testClock(): MutableClock = MutableClock()
}
