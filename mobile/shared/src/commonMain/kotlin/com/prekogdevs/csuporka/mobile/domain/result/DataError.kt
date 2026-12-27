package com.prekogdevs.csuporka.mobile.domain.result

/**
 * The app-wide error of an operation that reaches the backend, or that checks a request the way the
 * backend does. Each case names the contract error codes (`ErrorCode` in the contract, defined in
 * `openspec/specs/contract/api-errors/spec.md`) and the failures that map onto it. Every contract
 * code maps onto exactly one case.
 */
sealed interface DataError : DomainError {

    /** No network, or the backend's host cannot be reached. */
    data object NoConnection : DataError

    /** The request timed out. */
    data object Timeout : DataError

    /** `UNAUTHENTICATED`, `INVALID_REFRESH_TOKEN`: the session is missing or over. */
    data object Unauthenticated : DataError

    /** `INVALID_PROVIDER_TOKEN`: the sign-in provider's token was rejected. */
    data object SignInRejected : DataError

    /** `NOT_FOUND`. */
    data object NotFound : DataError

    /** `DAY_ALREADY_PLANNED`. */
    data object DayAlreadyPlanned : DataError

    /** `PAST_DAY_READ_ONLY`. */
    data object PastDayReadOnly : DataError

    /** `LIMIT_REACHED`. */
    data object LimitReached : DataError

    /** `CONFLICT`. */
    data object Conflict : DataError

    /**
     * `VALIDATION_FAILED`, and a failed recipe check in the app.
     *
     * @property fieldErrors the rules the request broke, in the contract's order.
     */
    data class Validation(val fieldErrors: List<FieldError>) : DataError

    /** `INTERNAL_ERROR`, and any 5xx response. */
    data object Server : DataError

    /**
     * `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE`, `ROUTE_NOT_FOUND`, and a response the app
     * cannot read. These point to a bug in the app or the backend, not to something the user did.
     */
    data object Unexpected : DataError
}
