package com.prekogdevs.csuporka.backend.identity.infra.provider

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Configuration

class AuthPropertiesTest {

    private val runner = ApplicationContextRunner().withUserConfiguration(PropertiesOnly::class.java)

    @Test
    fun `several comma-separated client IDs are read, without blanks`() {
        runner.withPropertyValues(GOOGLE + "one, two,", APPLE + "three").run { context ->
            assertThat(context.startupFailure).isNull()
            val properties = context.getBean(AuthProperties::class.java)
            assertThat(properties.googleClientIds).containsExactlyInAnyOrder("one", "two")
            assertThat(properties.appleClientIds).containsExactlyInAnyOrder("three")
        }
    }

    @Test
    fun `the app does not start with an empty list`() {
        runner.withPropertyValues(GOOGLE, APPLE + "three").run { assertThat(it.startupFailure).isNotNull() }
        runner.withPropertyValues(GOOGLE + "one", APPLE + " , ").run { assertThat(it.startupFailure).isNotNull() }
    }

    @Test
    fun `the app does not start without a list`() {
        runner.withPropertyValues(GOOGLE + "one").run { assertThat(it.startupFailure).isNotNull() }
        runner.withPropertyValues(APPLE + "three").run { assertThat(it.startupFailure).isNotNull() }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AuthProperties::class)
    class PropertiesOnly

    private companion object {
        const val GOOGLE = "csuporka.auth.google-client-ids="
        const val APPLE = "csuporka.auth.apple-client-ids="
    }
}
