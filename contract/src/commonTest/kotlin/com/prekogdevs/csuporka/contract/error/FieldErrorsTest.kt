package com.prekogdevs.csuporka.contract.error

import kotlin.test.Test
import kotlin.test.assertEquals

class FieldErrorsTest {
    @Test
    fun onlyTooLongAndTooManyKeepTheLimit() {
        FieldErrorCode.entries.forEach { code ->
            val max = if (code == FieldErrorCode.TOO_LONG || code == FieldErrorCode.TOO_MANY) 5 else null
            assertEquals(FieldErrorDto("name", code, min = null, max = max), fieldError("name", code, max = 5))
        }
    }
}
