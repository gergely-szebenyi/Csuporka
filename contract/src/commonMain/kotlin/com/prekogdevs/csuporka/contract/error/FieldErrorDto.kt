package com.prekogdevs.csuporka.contract.error

import kotlinx.serialization.Serializable

/**
 * One rule that one field of a request broke.
 *
 * @property field the path of the field in the request body, such as `ingredients[2].unit`.
 * @property code what rule the field broke.
 * @property min the minimum for [FieldErrorCode.TOO_SHORT], `null` otherwise.
 * @property max the maximum for [FieldErrorCode.TOO_LONG] and [FieldErrorCode.TOO_MANY], `null`
 *   otherwise.
 */
@Serializable
public data class FieldErrorDto(
    val field: String,
    val code: FieldErrorCode,
    val min: Int?,
    val max: Int?,
)
