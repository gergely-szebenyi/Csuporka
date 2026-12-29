package com.prekogdevs.csuporka.backend.common.error

import com.prekogdevs.csuporka.contract.error.ErrorCode
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException

/**
 * Turns every exception that leaves a controller into the contract's problem response
 * (`specs/contract/api-errors`). Only unexpected failures are logged (`backend/backend-errors`).
 */
@RestControllerAdvice
class GlobalExceptionHandler(
    private val writer: ProblemResponseWriter,
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(FieldValidationException::class)
    fun fieldValidation(e: FieldValidationException, response: HttpServletResponse) =
        writer.write(response, ErrorCode.VALIDATION_FAILED, e.fieldErrors)

    @ExceptionHandler(HttpMessageNotReadableException::class, MissingServletRequestParameterException::class)
    fun malformed(response: HttpServletResponse) =
        writer.write(response, ErrorCode.MALFORMED_REQUEST)

    /** An unreadable path variable names no item, so it is not found; an unreadable query parameter is malformed. */
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun typeMismatch(e: MethodArgumentTypeMismatchException, response: HttpServletResponse) =
        if (e.parameter.hasParameterAnnotation(PathVariable::class.java)) {
            writer.write(response, ErrorCode.NOT_FOUND)
        } else {
            writer.write(response, ErrorCode.MALFORMED_REQUEST)
        }

    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun unsupportedMediaType(response: HttpServletResponse) =
        writer.write(response, ErrorCode.UNSUPPORTED_MEDIA_TYPE)

    @ExceptionHandler(
        NoHandlerFoundException::class,
        NoResourceFoundException::class,
        HttpRequestMethodNotSupportedException::class,
    )
    fun routeNotFound(response: HttpServletResponse) =
        writer.write(response, ErrorCode.ROUTE_NOT_FOUND)

    @ExceptionHandler(NotFoundException::class)
    fun notFound(response: HttpServletResponse) =
        writer.write(response, ErrorCode.NOT_FOUND)

    @ExceptionHandler(ConflictException::class)
    fun conflict(e: ConflictException, response: HttpServletResponse) =
        writer.write(response, e.code)

    @ExceptionHandler(RejectedTokenException::class)
    fun rejectedToken(e: RejectedTokenException, response: HttpServletResponse) =
        writer.write(response, e.code)

    @ExceptionHandler(Exception::class)
    fun unexpected(e: Exception, response: HttpServletResponse) {
        log.error("Unexpected failure", e)
        writer.write(response, ErrorCode.INTERNAL_ERROR)
    }
}
