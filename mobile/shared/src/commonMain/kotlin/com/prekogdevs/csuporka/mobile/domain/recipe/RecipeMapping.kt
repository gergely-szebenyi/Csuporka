package com.prekogdevs.csuporka.mobile.domain.recipe

import com.prekogdevs.csuporka.contract.recipe.IngredientLineDto
import com.prekogdevs.csuporka.contract.recipe.RecipeRequestDto
import com.prekogdevs.csuporka.contract.recipe.Category as ContractCategory
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit as ContractMeasurementUnit

// Conversions between the app's recipe types and the contract's. Every `when` is exhaustive with no
// `else` branch, so a constant added on either side stops the build until both sides match.

internal fun Category.toContract(): ContractCategory =
    when (this) {
        Category.VEGETABLE_STEW -> ContractCategory.VEGETABLE_STEW
        Category.MEAT -> ContractCategory.MEAT
        Category.FISH -> ContractCategory.FISH
        Category.RICE -> ContractCategory.RICE
        Category.POTATO -> ContractCategory.POTATO
        Category.PASTA -> ContractCategory.PASTA
    }

internal fun ContractCategory.toDomain(): Category =
    when (this) {
        ContractCategory.VEGETABLE_STEW -> Category.VEGETABLE_STEW
        ContractCategory.MEAT -> Category.MEAT
        ContractCategory.FISH -> Category.FISH
        ContractCategory.RICE -> Category.RICE
        ContractCategory.POTATO -> Category.POTATO
        ContractCategory.PASTA -> Category.PASTA
    }

internal fun MeasurementUnit.toContract(): ContractMeasurementUnit =
    when (this) {
        MeasurementUnit.GRAM -> ContractMeasurementUnit.GRAM
        MeasurementUnit.DECAGRAM -> ContractMeasurementUnit.DECAGRAM
        MeasurementUnit.KILOGRAM -> ContractMeasurementUnit.KILOGRAM
        MeasurementUnit.MILLILITER -> ContractMeasurementUnit.MILLILITER
        MeasurementUnit.DECILITER -> ContractMeasurementUnit.DECILITER
        MeasurementUnit.LITER -> ContractMeasurementUnit.LITER
        MeasurementUnit.PIECE -> ContractMeasurementUnit.PIECE
        MeasurementUnit.TABLESPOON -> ContractMeasurementUnit.TABLESPOON
        MeasurementUnit.TEASPOON -> ContractMeasurementUnit.TEASPOON
        MeasurementUnit.COFFEE_SPOON -> ContractMeasurementUnit.COFFEE_SPOON
        MeasurementUnit.PINCH -> ContractMeasurementUnit.PINCH
    }

internal fun ContractMeasurementUnit.toDomain(): MeasurementUnit =
    when (this) {
        ContractMeasurementUnit.GRAM -> MeasurementUnit.GRAM
        ContractMeasurementUnit.DECAGRAM -> MeasurementUnit.DECAGRAM
        ContractMeasurementUnit.KILOGRAM -> MeasurementUnit.KILOGRAM
        ContractMeasurementUnit.MILLILITER -> MeasurementUnit.MILLILITER
        ContractMeasurementUnit.DECILITER -> MeasurementUnit.DECILITER
        ContractMeasurementUnit.LITER -> MeasurementUnit.LITER
        ContractMeasurementUnit.PIECE -> MeasurementUnit.PIECE
        ContractMeasurementUnit.TABLESPOON -> MeasurementUnit.TABLESPOON
        ContractMeasurementUnit.TEASPOON -> MeasurementUnit.TEASPOON
        ContractMeasurementUnit.COFFEE_SPOON -> MeasurementUnit.COFFEE_SPOON
        ContractMeasurementUnit.PINCH -> MeasurementUnit.PINCH
    }

internal fun IngredientLine.toContract(): IngredientLineDto =
    IngredientLineDto(quantity = quantity, unit = unit.toContract(), name = name)

/**
 * The contract request for this draft: name, description and ingredient lines unchanged, and the
 * categories in the enum's order.
 */
internal fun RecipeDraft.toRequestDto(): RecipeRequestDto =
    RecipeRequestDto(
        name = name,
        description = description,
        ingredients = ingredients.map { it.toContract() },
        categories = categories.sorted().map { it.toContract() },
    )
