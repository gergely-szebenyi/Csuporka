package com.prekogdevs.csuporka.mobile.domain.recipe

/**
 * A recipe being created or edited: the fields of [Recipe] without its ID. When a recipe is
 * edited, its ID travels next to the draft. [validate] checks it the way the backend does.
 *
 * @property description the free-text description; `""` when there is none.
 * @property categories the recipe's categories, each at most once.
 */
data class RecipeDraft(
    val name: String,
    val description: String,
    val ingredients: List<IngredientLine>,
    val categories: Set<Category>,
)
