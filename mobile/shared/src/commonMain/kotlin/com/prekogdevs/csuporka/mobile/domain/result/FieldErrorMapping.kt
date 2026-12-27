package com.prekogdevs.csuporka.mobile.domain.result

import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import com.prekogdevs.csuporka.contract.error.FieldErrorCode as ContractFieldErrorCode

/** Converts the contract's field error into the app's, field by field. */
internal fun FieldErrorDto.toDomain(): FieldError =
    FieldError(field = field, code = code.toDomain(), min = min, max = max)

private fun ContractFieldErrorCode.toDomain(): FieldErrorCode =
    when (this) {
        ContractFieldErrorCode.REQUIRED -> FieldErrorCode.REQUIRED
        ContractFieldErrorCode.TOO_SHORT -> FieldErrorCode.TOO_SHORT
        ContractFieldErrorCode.TOO_LONG -> FieldErrorCode.TOO_LONG
        ContractFieldErrorCode.TOO_MANY -> FieldErrorCode.TOO_MANY
        ContractFieldErrorCode.DUPLICATE -> FieldErrorCode.DUPLICATE
        ContractFieldErrorCode.INVALID_VALUE -> FieldErrorCode.INVALID_VALUE
        ContractFieldErrorCode.OUT_OF_RANGE -> FieldErrorCode.OUT_OF_RANGE
    }
