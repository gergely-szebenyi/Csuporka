package com.prekogdevs.csuporka.backend.common.security

import com.prekogdevs.csuporka.contract.auth.AuthPaths

/**
 * The only API paths that need no access token. The filter chain and the OpenAPI schema both read
 * this set, so they cannot disagree about which endpoints are protected.
 */
object PublicApiPaths {

    val ALL: Set<String> = setOf(AuthPaths.SIGN_IN, AuthPaths.REFRESH)

    /** Whether an endpoint at this API path needs an access token. */
    fun isProtected(path: String): Boolean = path !in ALL
}
