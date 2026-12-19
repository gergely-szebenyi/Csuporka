package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.json.InstantSerializer
import com.prekogdevs.csuporka.contract.json.UuidSerializer
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

/**
 * A whole recipe, as the recipe endpoints return it.
 *
 * @property id the recipe's UUID.
 * @property name the recipe's name.
 * @property description the free-text description; `""` when there is none.
 * @property ingredients the ingredient lines, in the order they were entered.
 * @property categories the recipe's categories.
 * @property createdAt when the recipe was created.
 * @property updatedAt when the recipe was last changed.
 */
@Serializable
public data class RecipeDto(
    @Serializable(with = UuidSerializer::class) val id: Uuid,
    val name: String,
    val description: String,
    val ingredients: List<IngredientLineDto>,
    val categories: List<Category>,
    @Serializable(with = InstantSerializer::class) val createdAt: Instant,
    @Serializable(with = InstantSerializer::class) val updatedAt: Instant,
)
