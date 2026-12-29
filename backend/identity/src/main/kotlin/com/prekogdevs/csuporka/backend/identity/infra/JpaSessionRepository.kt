package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.backend.identity.domain.Session
import com.prekogdevs.csuporka.backend.identity.domain.SessionRepository
import org.springframework.stereotype.Component
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

/** Runs inside the service's transactions. */
@Component
class JpaSessionRepository(
    private val sessions: SpringDataSessionRepository,
    private val refreshTokens: SpringDataRefreshTokenRepository,
) : SessionRepository {

    override fun create(session: Session, tokenHash: String) {
        sessions.saveAndFlush(session.toEntity())
        addToken(session.id, tokenHash, session.createdAt)
    }

    override fun findIdByTokenHash(tokenHash: String): Uuid? =
        refreshTokens.findSessionId(tokenHash)?.toKotlinUuid()

    override fun findForChange(id: Uuid): Session? = sessions.findLocked(id.toJavaUuid())?.toDomain()

    override fun isRotated(tokenHash: String): Boolean = refreshTokens.isRotated(tokenHash)

    override fun rotate(
        session: Session,
        tokenHash: String,
        newTokenHash: String,
        now: Instant,
        expiresAt: Instant,
    ) {
        // The old token first: a session may have only one current token.
        refreshTokens.markRotated(tokenHash, now.toStoredInstant())
        addToken(session.id, newTokenHash, now)
        sessions.updateExpiry(session.id.toJavaUuid(), expiresAt.toStoredInstant())
    }

    override fun delete(id: Uuid) = sessions.deleteSession(id.toJavaUuid())

    override fun delete(id: Uuid, userId: Uuid) =
        sessions.deleteSessionOfUser(id.toJavaUuid(), userId.toJavaUuid())

    override fun deleteExpired(now: Instant) = sessions.deleteExpired(now.toStoredInstant())

    private fun addToken(sessionId: Uuid, tokenHash: String, createdAt: Instant) {
        refreshTokens.saveAndFlush(
            RefreshTokenEntity(
                tokenHash = tokenHash,
                sessionId = sessionId.toJavaUuid(),
                createdAt = createdAt.toStoredInstant(),
                rotatedAt = null,
            ),
        )
    }
}
