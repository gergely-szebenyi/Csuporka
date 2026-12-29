package com.prekogdevs.csuporka.mobile.network

import com.prekogdevs.csuporka.mobile.config.Environment

/**
 * The address of the backend of [environment], without a trailing slash.
 *
 * [localHost] is the host of the local backend; when it is empty, [defaultLocalHost] is used.
 */
internal fun baseUrl(environment: Environment, localHost: String): String =
    when (environment) {
        Environment.LOCAL -> "http://${localHost.ifEmpty { defaultLocalHost }}:8080"
        // `.invalid` never resolves. `infra-vps` chooses the domains and replaces both.
        Environment.STAGING -> "https://staging.csuporka.invalid"
        Environment.PRODUCTION -> "https://csuporka.invalid"
    }
