package com.prekogdevs.csuporka.backend.security

import com.prekogdevs.csuporka.backend.common.security.ApiBearerTokenResolver
import com.prekogdevs.csuporka.backend.common.security.CurrentUserAuthenticationConverter
import com.prekogdevs.csuporka.backend.common.security.ProblemAuthenticationEntryPoint
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

/**
 * Under `/api` only sign-in and refresh are public; everything outside `/api` is public. Each
 * endpoint outside `/api` defines its own access in the chunk that adds it.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        converter: CurrentUserAuthenticationConverter,
        entryPoint: ProblemAuthenticationEntryPoint,
    ): SecurityFilterChain {
        http {
            csrf { disable() }
            formLogin { disable() }
            httpBasic { disable() }
            logout { disable() }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                // Any method, so an unsupported one still reaches 404 ROUTE_NOT_FOUND.
                PUBLIC_API_PATHS.forEach { authorize(it, permitAll) }
                authorize("/api/**", authenticated)
                authorize(anyRequest, permitAll)
            }
            oauth2ResourceServer {
                bearerTokenResolver = ApiBearerTokenResolver(PUBLIC_API_PATHS)
                authenticationEntryPoint = entryPoint
                jwt { jwtAuthenticationConverter = converter }
            }
            exceptionHandling { authenticationEntryPoint = entryPoint }
        }
        return http.build()
    }

    private companion object {
        val PUBLIC_API_PATHS = setOf(AuthPaths.SIGN_IN, AuthPaths.REFRESH)
    }
}
