package com.prekogdevs.csuporka.mobile.domain.result

/**
 * One rule that one field of a request broke, in the shape of the contract's `FieldErrorDto`.
 *
 * @property field the path of the field in the request, such as `ingredients[2].name`.
 * @property code what rule the field broke.
 * @property min the minimum for [FieldErrorCode.TOO_SHORT], `null` otherwise.
 * @property max the maximum for [FieldErrorCode.TOO_LONG] and [FieldErrorCode.TOO_MANY], `null`
 *   otherwise.
 */
data class FieldError(
    val field: String,
    val code: FieldErrorCode,
    val min: Int?,
    val max: Int?,
)

/**
 * The code of a [FieldError]: the contract's `FieldErrorCode`, with the same constants in the same
 * order. The two change together; the mapping in `FieldErrorMapping.kt` stops compiling when they
 * differ.
 */
enum class FieldErrorCode {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    TOO_MANY,
    DUPLICATE,
    INVALID_VALUE,
    OUT_OF_RANGE,
}
