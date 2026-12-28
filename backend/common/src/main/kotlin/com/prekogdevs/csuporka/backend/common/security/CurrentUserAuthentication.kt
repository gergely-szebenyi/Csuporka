package com.prekogdevs.csuporka.backend.common.security

import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException
import org.springframework.stereotype.Component
import kotlin.uuid.Uuid

/** An authenticated request; the principal is the [CurrentUser]. */
class CurrentUserAuthentication(
    private val currentUser: CurrentUser,
    private val token: Jwt,
) : AbstractAuthenticationToken(emptyList()) {

    init {
        isAuthenticated = true
    }

    override fun getPrincipal(): CurrentUser = currentUser

    override fun getCredentials(): Jwt = token
}

/**
 * Turns a checked token into a [CurrentUser]. A token whose user is gone is an authentication
 * failure (401); any other exception is left alone and becomes a 500.
 */
@Component
class CurrentUserAuthenticationConverter(
    private val households: CurrentHouseholdLookup,
) : Converter<Jwt, AbstractAuthenticationToken> {

    override fun convert(source: Jwt): AbstractAuthenticationToken {
        // The decoder has already checked that both claims are UUIDs.
        val userId = Uuid.parse(checkNotNull(source.subject))
        val sessionId = Uuid.parse(checkNotNull(source.getClaimAsString(AccessTokenClaims.SESSION)))
        val householdId = households.currentHouseholdOf(userId)
            ?: throw InvalidBearerTokenException("The token's user does not exist")
        return CurrentUserAuthentication(CurrentUser(userId, householdId, sessionId), source)
    }
}
