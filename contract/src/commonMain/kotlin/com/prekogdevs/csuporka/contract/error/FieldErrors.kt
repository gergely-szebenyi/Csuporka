package com.prekogdevs.csuporka.contract.error

/**
 * Builds a field error with the limits `specs/contract/api-errors` allows for [code]: [max] is
 * kept only for [FieldErrorCode.TOO_LONG] and [FieldErrorCode.TOO_MANY], and `min` is always
 * `null` because no validator reports [FieldErrorCode.TOO_SHORT] yet.
 */
internal fun fieldError(field: String, code: FieldErrorCode, max: Int? = null): FieldErrorDto =
    FieldErrorDto(
        field = field,
        code = code,
        min = null,
        max = if (code == FieldErrorCode.TOO_LONG || code == FieldErrorCode.TOO_MANY) max else null,
    )
