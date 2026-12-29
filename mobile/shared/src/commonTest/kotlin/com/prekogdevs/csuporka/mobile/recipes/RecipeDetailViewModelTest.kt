package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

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

    /** Collects the events while the test runs. */
    private fun TestScope.eventsOf(viewModel: RecipeDetailViewModel): List<RecipeDetailEvent> {
        val events = mutableListOf<RecipeDetailEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }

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

    @Test
    fun cancelling_closesTheDialogAndDeletesNothing() = runTest {
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        viewModel.onAction(RecipeDetailAction.OnDeleteClick)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe, isDeleteDialogOpen = true))

        viewModel.onAction(RecipeDetailAction.OnDeleteCancel)

        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe))
        assertThat(repository.deletedIds).isEmpty()
        assertThat(events).isEmpty()
    }

    @Test
    fun confirming_deletesTheRecipeOnce_andThenSaysSo() = runTest {
        val viewModel = viewModel()
        val events = eventsOf(viewModel)
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        viewModel.onAction(RecipeDetailAction.OnDeleteClick)

        viewModel.onAction(RecipeDetailAction.OnDeleteConfirm)
        viewModel.onAction(RecipeDetailAction.OnDeleteConfirm)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe, isDeleting = true))
        assertThat(events).isEmpty()

        hold.complete(Unit)

        assertThat(repository.deletedIds).containsExactly(recipe.id)
        assertThat(events).containsExactly(RecipeDetailEvent.Deleted)
    }

    @Test
    fun failedDelete_keepsTheRecipe_andTheNextTryClearsTheMessage() = runTest {
        repository.deletion = Result.Error(DataError.NoConnection)
        val viewModel = viewModel()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeDetailAction.OnDeleteConfirm)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe, hasDeleteFailed = true))
        assertThat(events).isEmpty()

        repository.hold = CompletableDeferred()
        viewModel.onAction(RecipeDetailAction.OnDeleteConfirm)
        assertThat(viewModel.state.value).isEqualTo(RecipeDetailState(recipe = recipe, isDeleting = true))
    }

    @Test
    fun recipeAlreadyGone_countsAsDeleted() = runTest {
        repository.deletion = Result.Error(DataError.NotFound)
        val viewModel = viewModel()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeDetailAction.OnDeleteConfirm)

        assertThat(events).containsExactly(RecipeDetailEvent.Deleted)
        assertThat(viewModel.state.value.hasDeleteFailed).isEqualTo(false)
    }
}
