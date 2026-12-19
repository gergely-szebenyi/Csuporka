package com.prekogdevs.csuporka.contract.auth

import kotlin.test.Test
import kotlin.test.assertEquals

class AuthPathsTest {
    @Test
    fun pathsAreExact() {
        assertEquals("/api/auth/sign-in", AuthPaths.SIGN_IN)
        assertEquals("/api/auth/refresh", AuthPaths.REFRESH)
        assertEquals("/api/auth/logout", AuthPaths.LOGOUT)
    }
}
