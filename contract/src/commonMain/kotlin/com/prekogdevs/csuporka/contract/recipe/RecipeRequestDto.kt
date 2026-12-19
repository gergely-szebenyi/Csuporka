package com.prekogdevs.csuporka.contract.recipe

import kotlinx.serialization.Serializable

/**
 * The body of a recipe create and of a recipe update; an update replaces the whole recipe. Checked
 * with [validateRecipe], which reports field errors in the order of these properties.
 *
 * @property name the recipe's name.
 * @property description the free-text description; `""` when there is none.
 * @property ingredients the ingredient lines, in the order the person entered them.
 * @property categories the recipe's categories; a list, so that a repeated category can be reported
 *   at its index.
 */
@Serializable
public data class RecipeRequestDto(
    val name: String,
    val description: String,
    val ingredients: List<IngredientLineDto>,
    val categories: List<Category>,
)
