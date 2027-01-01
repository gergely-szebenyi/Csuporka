package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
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
class RecipeListViewModelTest {

    private val repository = FakeRecipeRepository()
    private val recipes = summaries("Bableves", "Lecsó")

    private lateinit var viewModel: RecipeListViewModel
    private val state get() = viewModel.state.value

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = RecipeListViewModel(repository)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun showList() {
        repository.recipes = Result.Success(recipes)
        viewModel.onAction(RecipeListAction.OnShow)
    }

    @Test
    fun creatingIt_loadsNothing() {
        assertThat(repository.listCalls).isEqualTo(0)
        assertThat(state).isEqualTo(RecipeListState())
    }

    @Test
    fun firstLoad_isLoadingAndThenShowsTheList() {
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        showList()
        assertThat(state).isEqualTo(RecipeListState(recipes = null, isRefreshing = false, error = null))

        hold.complete(Unit)

        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))
    }

    @Test
    fun householdWithoutRecipes_isAnEmptyList() {
        viewModel.onAction(RecipeListAction.OnShow)

        assertThat(state).isEqualTo(RecipeListState(recipes = emptyList()))
    }

    @Test
    fun failedFirstLoad_showsTheError_andTryingAgainLoads() {
        repository.recipes = Result.Error(DataError.NoConnection)
        viewModel.onAction(RecipeListAction.OnShow)
        assertThat(state).isEqualTo(RecipeListState(error = DataError.NoConnection))

        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        repository.recipes = Result.Success(recipes)
        viewModel.onAction(RecipeListAction.OnRetryClick)
        assertThat(state).isEqualTo(RecipeListState())

        hold.complete(Unit)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))
    }

    @Test
    fun showingItAgain_keepsTheListWhileItReloads() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        repository.recipes = Result.Success(summaries("Bableves"))

        viewModel.onAction(RecipeListAction.OnShow)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))

        hold.complete(Unit)
        assertThat(state).isEqualTo(RecipeListState(recipes = summaries("Bableves")))
    }

    @Test
    fun pullingDown_isRefreshingUntilTheAnswer() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold

        viewModel.onAction(RecipeListAction.OnRefresh)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes, isRefreshing = true))
        assertThat(state.isRefreshing).isTrue()

        hold.complete(Unit)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))
        assertThat(state.isRefreshing).isFalse()
    }

    @Test
    fun failedReload_keepsTheListWithTheError_untilAReloadSucceeds() {
        showList()
        repository.recipes = Result.Error(DataError.Timeout)
        viewModel.onAction(RecipeListAction.OnRefresh)
        val failed = RecipeListState(recipes = recipes, error = DataError.Timeout)
        assertThat(state).isEqualTo(failed)

        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        repository.recipes = Result.Success(recipes)
        viewModel.onAction(RecipeListAction.OnShow)
        assertThat(state).isEqualTo(failed)

        hold.complete(Unit)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))
    }

    @Test
    fun newLoad_cancelsTheRunningOne() {
        val slow = CompletableDeferred<Unit>()
        repository.hold = slow
        repository.recipes = Result.Success(summaries("Régi"))
        viewModel.onAction(RecipeListAction.OnShow)

        repository.hold = null
        showList()
        slow.complete(Unit)

        assertThat(repository.listCalls).isEqualTo(2)
        assertThat(state).isEqualTo(RecipeListState(recipes = recipes))
    }
}
