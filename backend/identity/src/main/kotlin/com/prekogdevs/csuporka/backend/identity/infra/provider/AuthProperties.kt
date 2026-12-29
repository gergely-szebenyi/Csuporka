package com.prekogdevs.csuporka.backend.identity.infra.provider

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Csuporka's own client IDs at the sign-in providers, from `csuporka.auth` (`GOOGLE_CLIENT_IDS` and
 * `APPLE_CLIENT_IDS` on the servers). A provider without a client ID stops the app at startup.
 */
@ConfigurationProperties(prefix = "csuporka.auth")
class AuthProperties(googleClientIds: List<String>, appleClientIds: List<String>) {

    val googleClientIds: Set<String> = clientIds(googleClientIds, "google-client-ids")

    val appleClientIds: Set<String> = clientIds(appleClientIds, "apple-client-ids")

    private fun clientIds(values: List<String>, name: String): Set<String> =
        values.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            .also { require(it.isNotEmpty()) { "csuporka.auth.$name must name at least one client ID" } }
}
