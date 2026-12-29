package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result

/** The household's recipes. No function throws; every failure is a [DataError]. */
internal interface RecipeRepository {

    /** Every recipe of the household, in the order the collection shows them. */
    suspend fun getRecipes(): Result<List<RecipeSummary>, DataError>

    /** The whole recipe, or [DataError.NotFound] when it does not exist any more. */
    suspend fun getRecipe(id: RecipeId): Result<Recipe, DataError>

    /** Saves [draft] as a new recipe. */
    suspend fun createRecipe(draft: RecipeDraft): EmptyResult<DataError>

    /** Replaces the recipe's content with [draft], or gives [DataError.NotFound] when it does not exist any more. */
    suspend fun updateRecipe(id: RecipeId, draft: RecipeDraft): EmptyResult<DataError>

    /** Deletes the recipe for good, or gives [DataError.NotFound] when it is already gone. */
    suspend fun deleteRecipe(id: RecipeId): EmptyResult<DataError>
}
