package com.prekogdevs.csuporka.backend.common.openapi

import com.prekogdevs.csuporka.contract.error.ErrorCode

/**
 * The error codes this endpoint returns besides the shared ones (500 `INTERNAL_ERROR`, 401
 * `UNAUTHENTICATED` when protected, 400 `MALFORMED_REQUEST` with input, 415
 * `UNSUPPORTED_MEDIA_TYPE` with a body), which the OpenAPI schema adds by itself. Each code is
 * documented under its status from the error catalogue.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class ApiErrors(vararg val codes: ErrorCode)
