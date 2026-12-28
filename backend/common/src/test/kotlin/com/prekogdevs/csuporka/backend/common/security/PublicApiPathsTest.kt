package com.prekogdevs.csuporka.backend.common.security

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import org.junit.jupiter.api.Test

/** Which API paths the filter chain and the OpenAPI schema treat as protected. */
class PublicApiPathsTest {

    @Test
    fun `sign-in and refresh are public`() {
        assertThat(PublicApiPaths.isProtected(AuthPaths.SIGN_IN)).isFalse()
        assertThat(PublicApiPaths.isProtected(AuthPaths.REFRESH)).isFalse()
    }

    @Test
    fun `logout and every other API path are protected`() {
        assertThat(PublicApiPaths.isProtected(AuthPaths.LOGOUT)).isTrue()
        assertThat(PublicApiPaths.isProtected("/api/probe/me")).isTrue()
    }

    @Test
    fun `a path that only starts like a public one is protected`() {
        assertThat(PublicApiPaths.isProtected("${AuthPaths.SIGN_IN}/extra")).isTrue()
    }
}
