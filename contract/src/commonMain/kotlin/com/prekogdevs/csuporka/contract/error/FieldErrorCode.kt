package com.prekogdevs.csuporka.contract.error

import kotlinx.serialization.Serializable

/**
 * The code of a field error. The meaning of each code is defined in
 * `openspec/specs/contract/api-errors/spec.md`, requirement "Field error codes".
 */
@Serializable
public enum class FieldErrorCode {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    TOO_MANY,
    DUPLICATE,
    INVALID_VALUE,
    OUT_OF_RANGE,
}
