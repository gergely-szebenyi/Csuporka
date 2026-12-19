package com.prekogdevs.csuporka.contract.error

import kotlinx.serialization.Serializable

/**
 * The body of every error response, an RFC 9457 problem. The standard fields `type` and `instance`
 * are not part of the contract and are skipped when read.
 *
 * @property status the HTTP status of the response.
 * @property code the stable error code the app decides on.
 * @property title English text for developers; never shown to the user.
 * @property detail English text for developers; never shown to the user.
 * @property fieldErrors at least one entry when [code] is [ErrorCode.VALIDATION_FAILED], empty
 *   otherwise.
 */
@Serializable
public data class ProblemDto(
    val status: Int,
    val code: ErrorCode,
    val title: String,
    val detail: String,
    val fieldErrors: List<FieldErrorDto>,
)
