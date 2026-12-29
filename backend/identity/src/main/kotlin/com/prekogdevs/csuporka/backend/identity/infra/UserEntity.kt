package com.prekogdevs.csuporka.backend.identity.infra

import com.prekogdevs.csuporka.contract.auth.AuthProvider
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.PostLoad
import jakarta.persistence.PostPersist
import jakarta.persistence.Table
import jakarta.persistence.Transient
import org.hibernate.annotations.DynamicUpdate
import org.springframework.data.domain.Persistable
import java.time.Instant
import java.util.UUID

/**
 * The `identity.users` row. The household is a plain ID column, not an association: callers read
 * the user, then the household by ID. The foreign key lives in the database.
 *
 * `@DynamicUpdate`: an update names only the changed columns, so moving the user to a household does
 * not write back an old name that a sign-in has just replaced.
 */
@Entity
@DynamicUpdate
@Table(name = "users", schema = "identity")
class UserEntity(
    @Id
    @Column(name = "id")
    private val id: UUID,
    @Enumerated(EnumType.STRING)
    @Column(name = "provider")
    val provider: AuthProvider,
    @Column(name = "provider_user_id")
    val providerUserId: String,
    @Column(name = "household_id")
    var householdId: UUID,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "name")
    val name: String?,
    @Column(name = "email")
    val email: String?,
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
