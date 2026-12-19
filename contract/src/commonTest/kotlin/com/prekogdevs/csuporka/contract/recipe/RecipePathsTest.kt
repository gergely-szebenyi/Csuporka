package com.prekogdevs.csuporka.contract.recipe

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class RecipePathsTest {
    private val lower = "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b"

    @Test
    fun pathsAreExact() {
        assertEquals("/api/recipes", RecipePaths.RECIPES)
        assertEquals("/api/recipes/{recipeId}", RecipePaths.RECIPE)
    }

    @Test
    fun recipePathFillsInTheLowercaseUuid() {
        val id = Uuid.parse(lower.uppercase())
        assertEquals("/api/recipes/$lower", RecipePaths.recipe(id))
        assertEquals(RecipePaths.RECIPE.replace("{recipeId}", lower), RecipePaths.recipe(id))
    }
}
