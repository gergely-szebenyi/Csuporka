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

/**
 * The `identity.households` row. The ID is assigned by the backend, so [Persistable] tells Spring
 * Data whether a row is new, and a new household is inserted without a SELECT first.
 */
@Entity
@Table(name = "households", schema = "identity")
class HouseholdEntity(
    @Id
    @Column(name = "id")
    private val id: UUID,
    @Column(name = "name")
    var name: String?,
    @Column(name = "created_at")
    val createdAt: Instant,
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
