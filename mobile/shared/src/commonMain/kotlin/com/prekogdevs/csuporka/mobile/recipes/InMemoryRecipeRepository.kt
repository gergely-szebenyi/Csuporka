package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.uuid.Uuid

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

    override suspend fun createRecipe(draft: RecipeDraft): EmptyResult<DataError> {
        recipes = (recipes + draft.toRecipe(RecipeId(Uuid.random()))).sortedWith(HungarianOrder)
        return Result.Success(Unit)
    }

    override suspend fun updateRecipe(id: RecipeId, draft: RecipeDraft): EmptyResult<DataError> {
        if (recipes.none { it.id == id }) return Result.Error(DataError.NotFound)
        recipes = recipes.map { if (it.id == id) draft.toRecipe(id) else it }.sortedWith(HungarianOrder)
        return Result.Success(Unit)
    }

    override suspend fun deleteRecipe(id: RecipeId): EmptyResult<DataError> {
        val remaining = recipes.filterNot { it.id == id }
        if (remaining.size == recipes.size) return Result.Error(DataError.NotFound)
        recipes = remaining
        return Result.Success(Unit)
    }
}

private fun RecipeDraft.toRecipe(id: RecipeId) = Recipe(id, name, description, ingredients, categories)

/** Close enough to the backend's Hungarian collation for sample data: by first letter, then by the bare name. */
private val HungarianOrder: Comparator<Recipe> =
    compareBy({ HungarianLetters.indexOf(recipeLetter(it.name)) }, { it.name.withoutCaseAndAccents() })

private val HungarianLetters =
    "A B C Cs D Dz Dzs E F G Gy H I J K L Ly M N Ny O Ö P Q R S Sz T Ty U Ü V W X Y Z Zs".split(' ')
