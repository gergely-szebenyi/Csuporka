package com.prekogdevs.csuporka.mobile.domain.recipe

/**
 * A recipe, as `openspec/specs/contract/domain-recipe/spec.md`, requirement "Recipe fields",
 * defines.
 *
 * @property description the free-text description; `""` when there is none.
 * @property ingredients the ingredient lines, in the order the person entered them.
 * @property categories the recipe's categories, each at most once.
 */
data class Recipe(
    val id: RecipeId,
    val name: String,
    val description: String,
    val ingredients: List<IngredientLine>,
    val categories: Set<Category>,
)

/**
 * One ingredient line of a recipe, as `openspec/specs/contract/domain-recipe/spec.md`,
 * requirement "Ingredient lines", defines.
 *
 * @property quantity the amount as the person wrote it, such as `1/2` or `1-2`.
 */
data class IngredientLine(val quantity: String, val unit: MeasurementUnit, val name: String)
