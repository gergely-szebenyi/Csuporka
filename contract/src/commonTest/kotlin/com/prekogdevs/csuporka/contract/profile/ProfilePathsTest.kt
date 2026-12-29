package com.prekogdevs.csuporka.contract.profile

import kotlin.test.Test
import kotlin.test.assertEquals

class ProfilePathsTest {
    @Test
    fun pathIsExact() {
        assertEquals("/api/profile", ProfilePaths.PROFILE)
    }
}
