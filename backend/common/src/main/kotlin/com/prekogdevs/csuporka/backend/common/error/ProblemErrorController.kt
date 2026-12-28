package com.prekogdevs.csuporka.backend.common.error

import com.prekogdevs.csuporka.contract.error.ErrorCode
import jakarta.servlet.RequestDispatcher
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.boot.webmvc.error.ErrorController
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.RequestMapping

/**
 * Replaces Spring Boot's `/error` fallback, which the servlet container calls for errors that never
 * reached a controller. It answers with the contract's problem response instead of the whitelabel
 * page or Spring Boot's own error JSON.
 */
@Controller
class ProblemErrorController(
    private val writer: ProblemResponseWriter,
) : ErrorController {

    private val log = LoggerFactory.getLogger(javaClass)

    @RequestMapping("\${server.error.path:\${error.path:/error}}")
    fun error(request: HttpServletRequest, response: HttpServletResponse) {
        // A direct call to the error path is not an error dispatch: no endpoint has that path.
        val status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) as? Int ?: 404
        val code = when {
            status == 404 || status == 405 -> ErrorCode.ROUTE_NOT_FOUND
            status == 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE
            status in 400..499 -> ErrorCode.MALFORMED_REQUEST
            else -> ErrorCode.INTERNAL_ERROR
        }
        if (code == ErrorCode.INTERNAL_ERROR) {
            log.error("Unexpected failure", request.getAttribute(RequestDispatcher.ERROR_EXCEPTION) as? Throwable)
        }
        writer.write(response, code)
    }
}
