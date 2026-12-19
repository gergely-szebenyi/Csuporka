package com.prekogdevs.csuporka.contract.error

import kotlinx.serialization.Serializable

/**
 * The stable code of an error response. The meaning of each code, its HTTP status and when it is
 * used are defined in `openspec/specs/contract/api-errors/spec.md`. A change that adds a code to a
 * spec adds it here in the same change.
 */
@Serializable
public enum class ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_REQUEST,
    UNSUPPORTED_MEDIA_TYPE,
    UNAUTHENTICATED,
    INVALID_PROVIDER_TOKEN,
    INVALID_REFRESH_TOKEN,
    NOT_FOUND,
    ROUTE_NOT_FOUND,
    DAY_ALREADY_PLANNED,
    PAST_DAY_READ_ONLY,
    LIMIT_REACHED,
    CONFLICT,
    INTERNAL_ERROR,
}
