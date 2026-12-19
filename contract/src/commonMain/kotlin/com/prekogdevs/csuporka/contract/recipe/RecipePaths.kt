package com.prekogdevs.csuporka.contract.recipe

import kotlin.uuid.Uuid

/**
 * The paths of the recipe endpoints. The KDoc of each path states its methods, their bodies and
 * their success statuses; the backend's mappings must match it.
 */
public object RecipePaths {
    /** `GET`: 200 [RecipeListDto]. `POST` (body [RecipeRequestDto]): 201 [RecipeDto]. */
    public const val RECIPES: String = "/api/recipes"

    /**
     * `GET`: 200 [RecipeDto]. `PUT` (body [RecipeRequestDto]): 200 [RecipeDto]. `DELETE`: 204.
     * Fill in `{recipeId}` with [recipe].
     */
    public const val RECIPE: String = "/api/recipes/{recipeId}"

    /** [RECIPE] with the recipe's UUID filled in, in lowercase canonical form. */
    public fun recipe(id: Uuid): String = "/api/recipes/${id.toHexDashString()}"
}
