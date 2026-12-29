package com.prekogdevs.csuporka.backend.identity.domain

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Sessions with their refresh tokens, which are known only by their hash. Deleting a session deletes
 * its tokens. Every function runs inside the caller's transaction.
 */
interface SessionRepository {

    /** Stores a new session with its first refresh token. */
    fun create(session: Session, tokenHash: String)

    /** The session a refresh token belongs to, whether the token is current or rotated. */
    fun findIdByTokenHash(tokenHash: String): Uuid?

    /** Locks the session until the transaction ends; `null` when it has ended, also during the wait. */
    fun findForChange(id: Uuid): Session?

    fun isRotated(tokenHash: String): Boolean

    /** Replaces the session's current token. */
    fun rotate(session: Session, tokenHash: String, newTokenHash: String, now: Instant, expiresAt: Instant)

    fun delete(id: Uuid)

    /** Does nothing when the user has no such session. */
    fun delete(id: Uuid, userId: Uuid)

    /** Deletes the sessions whose current refresh token has expired at [now]. */
    fun deleteExpired(now: Instant)
}
