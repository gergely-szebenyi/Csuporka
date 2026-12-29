package com.prekogdevs.csuporka.backend.recipes.domain

import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** A recipe in a household's collection. [ingredients] keep the order in which they were entered. */
data class Recipe(
    val id: Uuid,
    val householdId: Uuid,
    val name: String,
    val description: String,
    val ingredients: List<IngredientLine>,
    val categories: Set<Category>,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** One ingredient line; [quantity] is free text, such as `1/2` or `1-2`. */
data class IngredientLine(
    val quantity: String,
    val unit: MeasurementUnit,
    val name: String,
)

/** What the recipe collection shows of a recipe. */
data class RecipeSummary(
    val id: Uuid,
    val name: String,
    val categories: Set<Category>,
)
