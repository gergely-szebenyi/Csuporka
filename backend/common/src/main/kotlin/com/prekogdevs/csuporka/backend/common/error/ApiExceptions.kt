package com.prekogdevs.csuporka.backend.common.error

import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import org.springframework.http.HttpStatus

/**
 * A request broke field rules: 400 `VALIDATION_FAILED`. Controllers call the contract's validator
 * and throw this when it returns errors; the field errors are sent as the validator returned them.
 */
class FieldValidationException(val fieldErrors: List<FieldErrorDto>) : RuntimeException("Field validation failed") {
    init {
        require(fieldErrors.isNotEmpty()) { "A validation error needs at least one field error" }
    }
}

/** The item the request refers to does not exist or belongs to another household: 404 `NOT_FOUND`. */
class NotFoundException : RuntimeException("Not found")

/** The request conflicts with stored data: 409 with [code], `CONFLICT` when no specific code fits. */
class ConflictException(val code: ErrorCode = ErrorCode.CONFLICT) : RuntimeException("Conflict: $code") {
    init {
        require(ErrorCatalog.entry(code).status == HttpStatus.CONFLICT) { "$code is not a conflict code" }
    }
}

/**
 * The provider token of a sign-in or the refresh token of a refresh was rejected: 401 with [code].
 * It never says why.
 */
class RejectedTokenException(val code: ErrorCode) : RuntimeException("Rejected: $code") {
    init {
        require(code == ErrorCode.INVALID_PROVIDER_TOKEN || code == ErrorCode.INVALID_REFRESH_TOKEN) {
            "$code is not a code for a rejected token"
        }
    }
}
