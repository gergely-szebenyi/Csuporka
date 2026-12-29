package com.prekogdevs.csuporka.backend.recipes.infra

import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OrderColumn
import jakarta.persistence.PostLoad
import jakarta.persistence.PostPersist
import jakarta.persistence.Table
import jakarta.persistence.Transient
import org.springframework.data.domain.Persistable
import java.time.Instant
import java.util.UUID

/**
 * The `recipes.recipes` row with its ingredient lines and categories, which have no life of their
 * own. The household is a plain ID column: it belongs to another module.
 */
@Entity
@Table(name = "recipes", schema = "recipes")
class RecipeEntity(
    @Id
    @Column(name = "id")
    private val id: UUID,
    @Column(name = "household_id")
    val householdId: UUID,
    @Column(name = "name")
    var name: String,
    @Column(name = "description")
    var description: String,
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "recipe_ingredients",
        schema = "recipes",
        joinColumns = [JoinColumn(name = "recipe_id")],
    )
    @OrderColumn(name = "position")
    val ingredients: MutableList<IngredientLineEmbeddable>,
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "recipe_categories",
        schema = "recipes",
        joinColumns = [JoinColumn(name = "recipe_id")],
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    val categories: MutableSet<Category>,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "updated_at")
    var updatedAt: Instant,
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

/** A `recipes.recipe_ingredients` row. A data class, so Hibernate rewrites only the changed lines. */
@Embeddable
data class IngredientLineEmbeddable(
    @Column(name = "quantity")
    val quantity: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "unit")
    val unit: MeasurementUnit,
    @Column(name = "name")
    val name: String,
)
