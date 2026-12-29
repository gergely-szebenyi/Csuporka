package com.prekogdevs.csuporka.backend.recipes.api

import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.IngredientLineDto
import com.prekogdevs.csuporka.contract.recipe.RecipeDto
import com.prekogdevs.csuporka.contract.recipe.RecipeSummaryDto

internal fun Recipe.toDto() = RecipeDto(
    id = id,
    name = name,
    description = description,
    ingredients = ingredients.map { IngredientLineDto(quantity = it.quantity, unit = it.unit, name = it.name) },
    categories = categories.inFixedOrder(),
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun RecipeSummary.toDto() = RecipeSummaryDto(
    id = id,
    name = name,
    categories = categories.inFixedOrder(),
)

internal fun List<IngredientLineDto>.toDomain(): List<IngredientLine> =
    map { IngredientLine(quantity = it.quantity, unit = it.unit, name = it.name) }

/** The order of the contract's list, whatever order the request sent. */
private fun Set<Category>.inFixedOrder(): List<Category> = sortedBy { it.ordinal }
