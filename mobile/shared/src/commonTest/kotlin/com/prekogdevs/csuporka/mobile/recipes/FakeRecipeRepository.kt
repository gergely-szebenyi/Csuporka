package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.uuid.Uuid
import kotlinx.coroutines.CompletableDeferred

/** Answers with the results it is given. While [hold] is set, a call waits for it to complete. */
internal class FakeRecipeRepository : RecipeRepository {

    var recipes: Result<List<RecipeSummary>, DataError> = Result.Success(emptyList())
    var recipe: Result<Recipe, DataError> = Result.Error(DataError.NotFound)
    var saving: EmptyResult<DataError> = Result.Success(Unit)
    var deletion: EmptyResult<DataError> = Result.Success(Unit)
    var hold: CompletableDeferred<Unit>? = null

    var listCalls = 0
        private set
    val created = mutableListOf<RecipeDraft>()
    val updated = mutableListOf<Pair<RecipeId, RecipeDraft>>()
    val deletedIds = mutableListOf<RecipeId>()

    override suspend fun getRecipes(): Result<List<RecipeSummary>, DataError> {
        listCalls++
        val answer = recipes
        hold?.await()
        return answer
    }

    override suspend fun getRecipe(id: RecipeId): Result<Recipe, DataError> {
        val answer = recipe
        hold?.await()
        return answer
    }

    override suspend fun createRecipe(draft: RecipeDraft): EmptyResult<DataError> {
        created += draft
        val answer = saving
        hold?.await()
        return answer
    }

    override suspend fun updateRecipe(id: RecipeId, draft: RecipeDraft): EmptyResult<DataError> {
        updated += id to draft
        val answer = saving
        hold?.await()
        return answer
    }

    override suspend fun deleteRecipe(id: RecipeId): EmptyResult<DataError> {
        deletedIds += id
        val answer = deletion
        hold?.await()
        return answer
    }
}

internal fun recipeId(number: Int) =
    RecipeId(Uuid.parse("00000000-0000-4000-8000-${number.toString().padStart(12, '0')}"))

/** A list with these names, in this order. */
internal fun summaries(vararg names: String): List<RecipeSummary> =
    names.mapIndexed { index, name -> RecipeSummary(recipeId(index + 1), name, emptySet()) }

internal fun recipe(
    name: String = "Bableves",
    description: String = "",
    ingredients: List<IngredientLine> = emptyList(),
    categories: Set<Category> = emptySet(),
) = Recipe(recipeId(1), name, description, ingredients, categories)
