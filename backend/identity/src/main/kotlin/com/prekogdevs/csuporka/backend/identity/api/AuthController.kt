package com.prekogdevs.csuporka.backend.identity.api

import com.prekogdevs.csuporka.backend.common.error.FieldValidationException
import com.prekogdevs.csuporka.backend.common.openapi.ApiErrors
import com.prekogdevs.csuporka.backend.common.security.CurrentUser
import com.prekogdevs.csuporka.backend.identity.service.AuthService
import com.prekogdevs.csuporka.backend.identity.service.TokenPair
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import com.prekogdevs.csuporka.contract.auth.RefreshRequestDto
import com.prekogdevs.csuporka.contract.auth.SignInRequestDto
import com.prekogdevs.csuporka.contract.auth.TokenPairDto
import com.prekogdevs.csuporka.contract.auth.validateRefresh
import com.prekogdevs.csuporka.contract.auth.validateSignIn
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** The auth endpoints of the contract's [AuthPaths]. */
@RestController
class AuthController(
    private val auth: AuthService,
) {

    @PostMapping(AuthPaths.SIGN_IN)
    @ApiErrors(ErrorCode.VALIDATION_FAILED, ErrorCode.INVALID_PROVIDER_TOKEN)
    fun signIn(@RequestBody request: SignInRequestDto): TokenPairDto {
        requireValid(validateSignIn(request))
        return auth.signIn(request.provider, request.idToken, request.nonce, request.name).toDto()
    }

    @PostMapping(AuthPaths.REFRESH)
    @ApiErrors(ErrorCode.VALIDATION_FAILED, ErrorCode.INVALID_REFRESH_TOKEN)
    fun refresh(@RequestBody request: RefreshRequestDto): TokenPairDto {
        requireValid(validateRefresh(request))
        return auth.refresh(request.refreshToken).toDto()
    }

    @PostMapping(AuthPaths.LOGOUT)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@AuthenticationPrincipal currentUser: CurrentUser) =
        auth.logout(currentUser.userId, currentUser.sessionId)

    private fun requireValid(fieldErrors: List<FieldErrorDto>) {
        if (fieldErrors.isNotEmpty()) throw FieldValidationException(fieldErrors)
    }

    private fun TokenPair.toDto() = TokenPairDto(accessToken = accessToken, refreshToken = refreshToken)
}
