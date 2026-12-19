package com.prekogdevs.csuporka.contract.error

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The lists below are copied from `openspec/specs/contract/api-errors/spec.md`. When a spec adds a
 * code, add it to the enum and here in the same change.
 */
class ErrorCodeTest {
    @Test
    fun errorCodesMatchTheSpec() {
        val fromSpec = setOf(
            "VALIDATION_FAILED", "MALFORMED_REQUEST", "UNSUPPORTED_MEDIA_TYPE",
            "UNAUTHENTICATED", "INVALID_PROVIDER_TOKEN", "INVALID_REFRESH_TOKEN",
            "NOT_FOUND", "ROUTE_NOT_FOUND",
            "DAY_ALREADY_PLANNED", "PAST_DAY_READ_ONLY", "LIMIT_REACHED", "CONFLICT",
            "INTERNAL_ERROR",
        )
        assertEquals(fromSpec, ErrorCode.entries.map { it.name }.toSet())
    }

    @Test
    fun fieldErrorCodesMatchTheSpec() {
        val fromSpec = setOf(
            "REQUIRED", "TOO_SHORT", "TOO_LONG", "TOO_MANY", "DUPLICATE", "INVALID_VALUE", "OUT_OF_RANGE",
        )
        assertEquals(fromSpec, FieldErrorCode.entries.map { it.name }.toSet())
    }
}
