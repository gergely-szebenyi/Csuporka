package com.prekogdevs.csuporka.backend.recipes.infra

import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import java.time.temporal.ChronoUnit
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

internal fun RecipeEntity.toDomain() = Recipe(
    id = id.toKotlinUuid(),
    householdId = householdId.toKotlinUuid(),
    name = name,
    description = description,
    ingredients = ingredients.map { IngredientLine(quantity = it.quantity, unit = it.unit, name = it.name) },
    categories = categories.toSet(),
    createdAt = createdAt.toKotlinInstant(),
    updatedAt = updatedAt.toKotlinInstant(),
)

internal fun RecipeEntity.toSummary() = RecipeSummary(
    id = id.toKotlinUuid(),
    name = name,
    categories = categories.toSet(),
)

internal fun Recipe.toEntity() = RecipeEntity(
    id = id.toJavaUuid(),
    householdId = householdId.toJavaUuid(),
    name = name,
    description = description,
    ingredients = ingredients.mapTo(mutableListOf()) { it.toEmbeddable() },
    categories = categories.toMutableSet(),
    createdAt = createdAt.toStoredInstant(),
    updatedAt = updatedAt.toStoredInstant(),
)

/** Copies everything that an update can change from [recipe]. */
internal fun RecipeEntity.replaceContent(recipe: Recipe) {
    name = recipe.name
    description = recipe.description
    ingredients.clear()
    ingredients.addAll(recipe.ingredients.map { it.toEmbeddable() })
    categories.clear()
    categories.addAll(recipe.categories)
    updatedAt = recipe.updatedAt.toStoredInstant()
}

private fun IngredientLine.toEmbeddable() = IngredientLineEmbeddable(quantity = quantity, unit = unit, name = name)

// timestamptz keeps microseconds; cut the rest so a saved value equals the one read back.
private fun Instant.toStoredInstant(): java.time.Instant = toJavaInstant().truncatedTo(ChronoUnit.MICROS)
