package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.validate
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class InMemoryRecipeRepositoryTest {

    private val repository = InMemoryRecipeRepository()

    private suspend fun list(): List<RecipeSummary> {
        val result = repository.getRecipes()
        assertThat(result).isInstanceOf<Result.Success<List<RecipeSummary>>>()
        return (result as Result.Success).data
    }

    @Test
    fun startsWithTheFourteenSampleRecipes() = runTest {
        assertThat(list()).hasSize(14)
        assertThat(list().map { it.id }.distinct()).hasSize(14)
    }

    @Test
    fun oneSampleRecipeHasALinkAndNoIngredients() {
        val linkOnly = sampleRecipes.filter {
            it.ingredients.isEmpty() && parseDescription(it.description).links.isNotEmpty()
        }

        assertThat(linkOnly.map { it.name }).containsExactly("Rántott hal krumplipürével")
    }

    @Test
    fun everySampleRecipePassesTheContractsCheck() {
        val valid = sampleRecipes.all {
            RecipeDraft(it.name, it.description, it.ingredients, it.categories).validate() is Result.Success
        }

        assertThat(valid).isTrue()
    }

    @Test
    fun readsAWholeRecipe() = runTest {
        val expected = sampleRecipes.first()

        assertThat(repository.getRecipe(expected.id)).isEqualTo(Result.Success(expected))
    }

    @Test
    fun missingRecipe_isNotFound() = runTest {
        assertThat(repository.getRecipe(recipeId(99))).isEqualTo(Result.Error(DataError.NotFound))
        assertThat(repository.deleteRecipe(recipeId(99))).isEqualTo(Result.Error(DataError.NotFound))
    }

    @Test
    fun deletedRecipe_isGoneFromTheListAndCannotBeReadOrDeletedAgain() = runTest {
        val id = sampleRecipes.first().id

        assertThat(repository.deleteRecipe(id)).isEqualTo(Result.Success(Unit))

        assertThat(list().map { it.id }).isEqualTo(sampleRecipes.drop(1).map { it.id })
        assertThat(repository.getRecipe(id)).isEqualTo(Result.Error(DataError.NotFound))
        assertThat(repository.deleteRecipe(id)).isEqualTo(Result.Error(DataError.NotFound))
    }

    @Test
    fun newRepository_hasTheDeletedRecipeAgain() = runTest {
        repository.deleteRecipe(sampleRecipes.first().id)

        val result = InMemoryRecipeRepository().getRecipes() as Result.Success

        assertThat(result.data).hasSize(14)
    }
}
