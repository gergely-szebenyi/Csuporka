package com.prekogdevs.csuporka.contract.auth

import com.prekogdevs.csuporka.contract.error.FieldErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import com.prekogdevs.csuporka.contract.error.fieldError

/**
 * Checks a sign-in request as `openspec/specs/contract/contract-validation/spec.md` defines: an
 * empty or whitespace-only [SignInRequestDto.idToken] or [SignInRequestDto.nonce] is `REQUIRED`.
 * No length is limited, and [SignInRequestDto.name] is not checked.
 *
 * @return the field errors in field order; empty when the request is valid.
 */
public fun validateSignIn(request: SignInRequestDto): List<FieldErrorDto> = buildList {
    if (request.idToken.isBlank()) add(fieldError("idToken", FieldErrorCode.REQUIRED))
    if (request.nonce.isBlank()) add(fieldError("nonce", FieldErrorCode.REQUIRED))
}

/**
 * Checks a refresh request as `openspec/specs/contract/contract-validation/spec.md` defines: an
 * empty or whitespace-only [RefreshRequestDto.refreshToken] is `REQUIRED`. No length is limited.
 *
 * @return the field errors; empty when the request is valid.
 */
public fun validateRefresh(request: RefreshRequestDto): List<FieldErrorDto> = buildList {
    if (request.refreshToken.isBlank()) add(fieldError("refreshToken", FieldErrorCode.REQUIRED))
}
