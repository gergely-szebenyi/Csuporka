package com.prekogdevs.csuporka.backend

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

@Configuration(proxyBeanMethods = false)
class ApplicationConfig {

    /** The only source of the current time; tests replace it. */
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
