package com.prekogdevs.csuporka.backend.common.error

import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import com.prekogdevs.csuporka.contract.error.ProblemDto
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/**
 * Writes an error response: the contract's [ProblemDto] as `application/problem+json`. It writes
 * straight to the servlet response, so the request's `Accept` header never changes the answer.
 */
@Component
class ProblemResponseWriter(
    private val jsonMapper: JsonMapper,
) {

    fun write(response: HttpServletResponse, code: ErrorCode, fieldErrors: List<FieldErrorDto> = emptyList()) {
        val entry = ErrorCatalog.entry(code)
        val problem = ProblemDto(
            status = entry.status.value(),
            code = code,
            title = entry.title,
            detail = entry.detail,
            fieldErrors = fieldErrors,
        )
        response.resetBuffer()
        response.status = entry.status.value()
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        response.outputStream.write(jsonMapper.writeValueAsBytes(problem))
        response.flushBuffer()
    }
}
