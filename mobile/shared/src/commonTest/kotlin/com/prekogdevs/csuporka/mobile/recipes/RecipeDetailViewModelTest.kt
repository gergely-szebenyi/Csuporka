package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeDetailViewModelTest {

    private val recipe = recipe(name = "Lencsefőzelék fasírttal")
    private val repository = FakeRecipeRepository().apply { recipe = Result.Success(this@RecipeDetailViewModelTest.recipe) }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** As when its screen has just appeared. */
    private fun viewModel() =
        RecipeDetailViewModel(recipe.id, repository).apply { onAction(RecipeDetailAction.OnShow) }

    @Test
    fun opening_loadsTheRecipe() {
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        val viewModel = viewModel()
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState())

        hold.complete(Unit)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))
    }

    @Test
    fun failedLoad_showsTheError_andTryingAgainLoads() {
        repository.recipe = Result.Error(DataError.Timeout)
        val viewModel = viewModel()
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(loadError = DataError.Timeout))
        assertThat(viewModel.state.value.loadError).isEqualTo(DataError.Timeout)

        repository.recipe = Result.Success(recipe)
        viewModel.onAction(RecipeDetailAction.OnRetryClick)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))
    }

    @Test
    fun showingItAgain_reloads_andKeepsTheRecipeMeanwhile() {
        val viewModel = viewModel()
        val edited = recipe(name = "Lencsefőzelék")
        repository.recipe = Result.Success(edited)
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold

        viewModel.onAction(RecipeDetailAction.OnShow)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))
        hold.complete(Unit)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = edited))
    }

    @Test
    fun aNewLoad_stopsTheRunningOne() {
        val first = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.recipe = Result.Success(recipe(name = "Régi"))
        val viewModel = viewModel()
        repository.hold = null
        repository.recipe = Result.Success(recipe)
        viewModel.onAction(RecipeDetailAction.OnShow)

        first.complete(Unit)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))
    }

    @Test
    fun failedReload_keepsTheRecipe_unlessItIsGone() {
        val viewModel = viewModel()

        repository.recipe = Result.Error(DataError.NoConnection)
        viewModel.onAction(RecipeDetailAction.OnShow)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))

        repository.recipe = Result.Error(DataError.NotFound)
        viewModel.onAction(RecipeDetailAction.OnShow)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(loadError = DataError.NotFound))
    }

    @Test
    fun missingRecipe_isNotFound() {
        repository.recipe = Result.Error(DataError.NotFound)

        assertThat(viewModel().state.value).isEqualTo(RecipeDetailState(loadError = DataError.NotFound))
    }
}
