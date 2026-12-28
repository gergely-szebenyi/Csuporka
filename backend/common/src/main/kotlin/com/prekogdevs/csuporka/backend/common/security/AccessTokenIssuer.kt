package com.prekogdevs.csuporka.backend.common.security

import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Duration
import kotlin.uuid.Uuid

/** Issues access tokens; `be-auth` calls it at sign-in and refresh. */
@Component
class AccessTokenIssuer(
    private val accessTokenEncoder: JwtEncoder,
    private val clock: Clock,
) {

    fun issue(userId: Uuid, sessionId: Uuid): String {
        val issuedAt = clock.instant()
        val claims = JwtClaimsSet.builder()
            .subject(userId.toString())
            .claim(AccessTokenClaims.SESSION, sessionId.toString())
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(ACCESS_TOKEN_LIFETIME))
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return accessTokenEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
    }

    companion object {
        /** Fixed by `api-auth-tokens`, "Access tokens last 15 minutes". */
        val ACCESS_TOKEN_LIFETIME: Duration = Duration.ofMinutes(15)
    }
}
