package com.prekogdevs.csuporka.backend.identity.infra

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PostLoad
import jakarta.persistence.PostPersist
import jakarta.persistence.Table
import jakarta.persistence.Transient
import org.springframework.data.domain.Persistable
import java.time.Instant
import java.util.UUID

/** The `identity.refresh_tokens` row; [rotatedAt] is `null` for the session's current token. */
@Entity
@Table(name = "refresh_tokens", schema = "identity")
class RefreshTokenEntity(
    @Id
    @Column(name = "token_hash")
    val tokenHash: String,
    @Column(name = "session_id")
    val sessionId: UUID,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "rotated_at")
    val rotatedAt: Instant?,
) : Persistable<String> {

    @Transient
    private var newEntity: Boolean = true

    override fun getId(): String = tokenHash

    override fun isNew(): Boolean = newEntity

    @PostLoad
    @PostPersist
    fun markStored() {
        newEntity = false
    }
}
