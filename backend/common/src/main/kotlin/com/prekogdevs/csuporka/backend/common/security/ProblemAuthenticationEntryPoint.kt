package com.prekogdevs.csuporka.backend.common.security

import com.prekogdevs.csuporka.backend.common.error.ProblemResponseWriter
import com.prekogdevs.csuporka.contract.error.ErrorCode
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component

/** Every unusable or missing token: 401 `UNAUTHENTICATED`, never saying why, never logged. */
@Component
class ProblemAuthenticationEntryPoint(
    private val problemResponseWriter: ProblemResponseWriter,
) : AuthenticationEntryPoint {

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        // Before writing: the writer commits the response.
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
        problemResponseWriter.write(response, ErrorCode.UNAUTHENTICATED)
    }
}
