package com.prekogdevs.csuporka.mobile.domain.recipe

/**
 * A recipe as the recipe collection lists it: its ID, name and categories, from
 * `openspec/specs/contract/domain-recipe/spec.md`, requirement "Recipe fields".
 */
data class RecipeSummary(val id: RecipeId, val name: String, val categories: Set<Category>)
