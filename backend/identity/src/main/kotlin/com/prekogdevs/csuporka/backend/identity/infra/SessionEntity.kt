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

/** The `identity.sessions` row. */
@Entity
@Table(name = "sessions", schema = "identity")
class SessionEntity(
    @Id
    @Column(name = "id")
    private val id: UUID,
    @Column(name = "user_id")
    val userId: UUID,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "expires_at")
    val expiresAt: Instant,
) : Persistable<UUID> {

    @Transient
    private var newEntity: Boolean = true

    override fun getId(): UUID = id

    override fun isNew(): Boolean = newEntity

    @PostLoad
    @PostPersist
    fun markStored() {
        newEntity = false
    }
}
