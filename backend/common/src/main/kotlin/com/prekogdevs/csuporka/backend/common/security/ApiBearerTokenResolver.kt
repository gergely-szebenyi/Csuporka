package com.prekogdevs.csuporka.backend.common.security

import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver

/**
 * Reads the bearer token from the `Authorization` header only, and only on protected API paths:
 * outside `/api/` and on [publicPaths] the header is ignored, so a bad token never changes the
 * result there.
 */
class ApiBearerTokenResolver(
    private val publicPaths: Set<String>,
) : BearerTokenResolver {

    private val headerResolver = DefaultBearerTokenResolver()

    override fun resolve(request: HttpServletRequest): String? {
        val path = request.requestURI.removePrefix(request.contextPath)
        if (!path.startsWith("/api/") || path in publicPaths) return null
        return headerResolver.resolve(request)
    }
}
