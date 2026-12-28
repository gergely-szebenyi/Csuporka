package com.prekogdevs.csuporka.backend.common.error

import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.springframework.http.HttpStatus

/** The HTTP status and the fixed developer text of one error code. */
data class ErrorEntry(val status: HttpStatus, val title: String, val detail: String)

/**
 * The status, `title` and `detail` of every error code. The text is the same for every response
 * with that code and names no field, request value or internal detail (`backend/backend-errors`).
 */
object ErrorCatalog {

    fun entry(code: ErrorCode): ErrorEntry = when (code) {
        ErrorCode.VALIDATION_FAILED -> ErrorEntry(
            HttpStatus.BAD_REQUEST,
            "Validation failed",
            "One or more fields break a rule; see fieldErrors.",
        )
        ErrorCode.MALFORMED_REQUEST -> ErrorEntry(
            HttpStatus.BAD_REQUEST,
            "Malformed request",
            "The request could not be read.",
        )
        ErrorCode.UNSUPPORTED_MEDIA_TYPE -> ErrorEntry(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "Unsupported media type",
            "The request body must be sent as application/json.",
        )
        ErrorCode.UNAUTHENTICATED -> ErrorEntry(
            HttpStatus.UNAUTHORIZED,
            "Unauthenticated",
            "A valid access token is required.",
        )
        ErrorCode.INVALID_PROVIDER_TOKEN -> ErrorEntry(
            HttpStatus.UNAUTHORIZED,
            "Invalid provider token",
            "The sign-in provider's token was rejected.",
        )
        ErrorCode.INVALID_REFRESH_TOKEN -> ErrorEntry(
            HttpStatus.UNAUTHORIZED,
            "Invalid refresh token",
            "The refresh token is unknown, expired or already used.",
        )
        ErrorCode.NOT_FOUND -> ErrorEntry(
            HttpStatus.NOT_FOUND,
            "Not found",
            "The requested item does not exist.",
        )
        ErrorCode.ROUTE_NOT_FOUND -> ErrorEntry(
            HttpStatus.NOT_FOUND,
            "Route not found",
            "No endpoint exists for this path and method.",
        )
        ErrorCode.DAY_ALREADY_PLANNED -> ErrorEntry(
            HttpStatus.CONFLICT,
            "Day already planned",
            "The day already has a plan entry.",
        )
        ErrorCode.PAST_DAY_READ_ONLY -> ErrorEntry(
            HttpStatus.CONFLICT,
            "Past day is read-only",
            "Plan entries of past days cannot be changed.",
        )
        ErrorCode.LIMIT_REACHED -> ErrorEntry(
            HttpStatus.CONFLICT,
            "Limit reached",
            "The maximum number of items has been reached.",
        )
        ErrorCode.CONFLICT -> ErrorEntry(
            HttpStatus.CONFLICT,
            "Conflict",
            "The request conflicts with stored data.",
        )
        ErrorCode.INTERNAL_ERROR -> ErrorEntry(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal error",
            "An unexpected error occurred.",
        )
    }
}
