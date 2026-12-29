package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result

/**
 * Stands in for the backend so that the recipe screens can be tried: it starts with
 * [sampleRecipes] and forgets every change when the app closes. `app-recipes-connect` replaces it
 * with the real repository and deletes it together with `SampleRecipes.kt`.
 */
internal class InMemoryRecipeRepository : RecipeRepository {

    private var recipes: List<Recipe> = sampleRecipes

    override suspend fun getRecipes(): Result<List<RecipeSummary>, DataError> =
        Result.Success(recipes.map { RecipeSummary(it.id, it.name, it.categories) })

    override suspend fun getRecipe(id: RecipeId): Result<Recipe, DataError> =
        recipes.find { it.id == id }?.let { Result.Success(it) } ?: Result.Error(DataError.NotFound)

    override suspend fun deleteRecipe(id: RecipeId): EmptyResult<DataError> {
        val remaining = recipes.filterNot { it.id == id }
        if (remaining.size == recipes.size) return Result.Error(DataError.NotFound)
        recipes = remaining
        return Result.Success(Unit)
    }
}
