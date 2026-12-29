package com.prekogdevs.csuporka.backend.identity.service

import com.prekogdevs.csuporka.backend.common.error.RejectedTokenException
import com.prekogdevs.csuporka.backend.common.security.AccessTokenIssuer
import com.prekogdevs.csuporka.backend.identity.domain.Household
import com.prekogdevs.csuporka.backend.identity.domain.HouseholdRepository
import com.prekogdevs.csuporka.backend.identity.domain.ProviderTokenVerifier
import com.prekogdevs.csuporka.backend.identity.domain.Session
import com.prekogdevs.csuporka.backend.identity.domain.SessionRepository
import com.prekogdevs.csuporka.backend.identity.domain.User
import com.prekogdevs.csuporka.backend.identity.domain.UserRepository
import com.prekogdevs.csuporka.contract.auth.AuthProvider
import com.prekogdevs.csuporka.contract.error.ErrorCode
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid

/** Not a data class, so that no log can print the tokens by accident. */
class TokenPair(val accessToken: String, val refreshToken: String)

/** Signing in, refreshing the tokens and logging out (`api-auth-tokens`). */
@Service
class AuthService(
    private val providerTokens: ProviderTokenVerifier,
    private val users: UserRepository,
    private val households: HouseholdRepository,
    private val sessions: SessionRepository,
    private val accessTokens: AccessTokenIssuer,
    private val transactions: TransactionTemplate,
    private val clock: Clock,
) {

    /** Starts a new session; the first sign-in also creates the user and their personal household. */
    fun signIn(provider: AuthProvider, idToken: String, nonce: String): TokenPair {
        // Outside the transaction: a slow provider must not hold a database connection.
        val providerUserId = providerTokens.verify(provider, idToken, nonce)
            ?: throw RejectedTokenException(ErrorCode.INVALID_PROVIDER_TOKEN)
        return try {
            startSession(provider, providerUserId)
        } catch (_: DataIntegrityViolationException) {
            // Another first sign-in of the same person was faster; now its user is found.
            startSession(provider, providerUserId)
        }
    }

    /** Uses up [refreshToken] for a new pair. Using it a second time ends the session. */
    fun refresh(refreshToken: String): TokenPair =
        // Thrown only after the commit: inside, it would undo the end of the session.
        transactions.execute { rotate(refreshToken) }
            ?: throw RejectedTokenException(ErrorCode.INVALID_REFRESH_TOKEN)

    /** Ends the session. A refresh that is running is waited for, and its new token ends too. */
    fun logout(userId: Uuid, sessionId: Uuid) {
        transactions.executeWithoutResult { sessions.delete(sessionId, userId) }
    }

    private fun startSession(provider: AuthProvider, providerUserId: String): TokenPair = transactions.execute {
        val now = now()
        val user = users.findByProviderIdentity(provider, providerUserId)
            ?: createUser(provider, providerUserId, now)
        val refreshToken = RefreshTokens.generate()
        val session = Session(Uuid.random(), user.id, createdAt = now, expiresAt = now + REFRESH_TOKEN_LIFETIME)
        sessions.create(session, RefreshTokens.hash(refreshToken))
        TokenPair(accessTokens.issue(user.id, session.id), refreshToken)
    }

    private fun createUser(provider: AuthProvider, providerUserId: String, now: Instant): User {
        val household = households.save(Household(Uuid.random(), name = null, createdAt = now))
        return users.save(User(Uuid.random(), provider, providerUserId, household.id, createdAt = now))
    }

    /** `null` when the token is rejected. */
    private fun rotate(refreshToken: String): TokenPair? {
        val hash = RefreshTokens.hash(refreshToken)
        val sessionId = sessions.findIdByTokenHash(hash) ?: return null
        // From here on, refreshes and logouts of this session run one after the other.
        val session = sessions.findForChange(sessionId) ?: return null
        if (sessions.isRotated(hash)) {
            sessions.delete(session.id)
            return null
        }
        val now = now()
        if (now >= session.expiresAt) return null
        val newToken = RefreshTokens.generate()
        sessions.rotate(session, hash, RefreshTokens.hash(newToken), now, expiresAt = now + REFRESH_TOKEN_LIFETIME)
        return TokenPair(accessTokens.issue(session.userId, session.id), newToken)
    }

    private fun now(): Instant = clock.instant().toKotlinInstant()

    private companion object {
        /** Fixed by `api-auth-tokens`, "Refresh rotates the refresh token". */
        val REFRESH_TOKEN_LIFETIME = 30.days
    }
}
