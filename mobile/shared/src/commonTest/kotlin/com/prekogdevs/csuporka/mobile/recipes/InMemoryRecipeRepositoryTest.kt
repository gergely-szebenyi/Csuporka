package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.validate
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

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

    private fun draft(name: String) = RecipeDraft(name, "", emptyList(), emptySet())

    @Test
    fun newRecipes_standAtTheirPlaceInTheHungarianOrder() = runTest {
        sampleRecipes.forEach { repository.deleteRecipe(it.id) }

        val names = listOf("Csirkepaprikás", "Bableves", "Almás pite", "Cukkinis tészta", "3 perces tészta", "Áfonyás muffin")
        names.forEach { assertThat(repository.createRecipe(draft(it))).isEqualTo(Result.Success(Unit)) }

        assertThat(list().map { it.name }).containsExactly(
            "3 perces tészta", "Áfonyás muffin", "Almás pite", "Bableves", "Cukkinis tészta", "Csirkepaprikás",
        )
    }

    @Test
    fun savingARecipe_leavesTheSamplesInTheirOrder() = runTest {
        repository.createRecipe(draft("Almás pite"))

        assertThat(list().drop(1).map { it.name }).isEqualTo(sampleRecipes.map { it.name })
    }

    @Test
    fun updatedRecipe_keepsItsIdAndMovesToItsNewPlace() = runTest {
        val id = sampleRecipes.first().id
        val draft = RecipeDraft("Zserbó", "Diós", listOf(sampleRecipes.first().ingredients.first()), setOf(Category.PASTA))

        assertThat(repository.updateRecipe(id, draft)).isEqualTo(Result.Success(Unit))

        assertThat(list().last().id).isEqualTo(id)
        assertThat(repository.getRecipe(id)).isEqualTo(
            Result.Success(Recipe(id, draft.name, draft.description, draft.ingredients, draft.categories)),
        )
        assertThat(repository.updateRecipe(recipeId(99), draft)).isEqualTo(Result.Error(DataError.NotFound))
    }

    @Test
    fun newRepository_hasTheDeletedRecipeAgain() = runTest {
        repository.deleteRecipe(sampleRecipes.first().id)

        val result = InMemoryRecipeRepository().getRecipes() as Result.Success

        assertThat(result.data).hasSize(14)
    }
}
