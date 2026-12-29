package com.prekogdevs.csuporka.backend.identity.infra

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

/** Deletions are single statements; the database removes the session's refresh tokens with it. */
interface SpringDataSessionRepository : JpaRepository<SessionEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SessionEntity s WHERE s.id = :id")
    fun findLocked(id: UUID): SessionEntity?

    @Modifying
    @Query("UPDATE SessionEntity s SET s.expiresAt = :expiresAt WHERE s.id = :id")
    fun updateExpiry(id: UUID, expiresAt: Instant)

    @Modifying
    @Query("DELETE FROM SessionEntity s WHERE s.id = :id")
    fun deleteSession(id: UUID)

    @Modifying
    @Query("DELETE FROM SessionEntity s WHERE s.id = :id AND s.userId = :userId")
    fun deleteSessionOfUser(id: UUID, userId: UUID)

    @Modifying
    @Query("DELETE FROM SessionEntity s WHERE s.expiresAt <= :now")
    fun deleteExpired(now: Instant)
}

/** Tokens are read as plain values, never as entities, so no stale state is kept across a wait. */
interface SpringDataRefreshTokenRepository : JpaRepository<RefreshTokenEntity, String> {

    @Query("SELECT t.sessionId FROM RefreshTokenEntity t WHERE t.tokenHash = :tokenHash")
    fun findSessionId(tokenHash: String): UUID?

    @Query("SELECT count(t) > 0 FROM RefreshTokenEntity t WHERE t.tokenHash = :tokenHash AND t.rotatedAt IS NOT NULL")
    fun isRotated(tokenHash: String): Boolean

    @Modifying
    @Query("UPDATE RefreshTokenEntity t SET t.rotatedAt = :now WHERE t.tokenHash = :tokenHash")
    fun markRotated(tokenHash: String, now: Instant)
}
