package com.prekogdevs.csuporka.mobile.shopping

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingListViewModelTest {

    private val repository = FakeShoppingListRepository()
    private val lentils = recipeItem(1, "Lencse")
    private val onion = recipeItem(2, "Vöröshagyma")
    private val paper = manualItem(3, "WC-papír", checked = true)
    private val list = shoppingList(listOf(shoppingRecipe(1, "Lencsefőzelék", 5)), lentils, onion, paper)

    private lateinit var scope: CoroutineScope
    private lateinit var viewModel: ShoppingListViewModel
    private val events = mutableListOf<ShoppingListEvent>()
    private val state get() = viewModel.state.value

    @BeforeTest
    fun setUp() {
        val dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        scope = CoroutineScope(dispatcher)
        viewModel = ShoppingListViewModel(repository)
        scope.launch { viewModel.events.collect { events += it } }
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun showList(list: ShoppingList = this.list) {
        repository.list = Result.Success(list)
        viewModel.onAction(ShoppingListAction.OnShow)
    }

    private fun check(id: ShoppingItemId, checked: Boolean) =
        viewModel.onAction(ShoppingListAction.OnCheckedChange(listOf(id), checked))

    private fun isChecked(id: ShoppingItemId) = state.list!!.items.first { it.id == id }.checked

    @Test
    fun firstLoad_isLoadingAndThenShowsTheList() {
        val hold = CompletableDeferred<Unit>()
        repository.holdList = hold
        showList()
        assertThat(state).isEqualTo(ShoppingListState())

        hold.complete(Unit)
        assertThat(state).isEqualTo(ShoppingListState(list = list))
    }

    @Test
    fun failedFirstLoad_showsTheError_andTryingAgainLoads() {
        repository.list = Result.Error(DataError.NoConnection)
        viewModel.onAction(ShoppingListAction.OnShow)
        assertThat(state).isEqualTo(ShoppingListState(error = DataError.NoConnection))

        repository.list = Result.Success(list)
        viewModel.onAction(ShoppingListAction.OnRetryClick)
        assertThat(state).isEqualTo(ShoppingListState(list = list))
    }

    @Test
    fun theFailureOfTheFirstLoad_goesAwayWithTheNextTry() {
        repository.list = Result.Error(DataError.NoConnection)
        viewModel.onAction(ShoppingListAction.OnShow)
        repository.holdList = CompletableDeferred()
        viewModel.onAction(ShoppingListAction.OnRetryClick)
        assertThat(state).isEqualTo(ShoppingListState())
    }

    @Test
    fun beforeTheFirstLoad_checkingAndRemovingShowNothing() {
        check(lentils.id, true)
        viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick)
        assertThat(state).isEqualTo(ShoppingListState())
        assertThat(repository.removed).isEmpty()
    }

    @Test
    fun failedRefresh_keepsTheListWithTheError() {
        showList()
        repository.list = Result.Error(DataError.Timeout)
        val hold = CompletableDeferred<Unit>()
        repository.holdList = hold

        viewModel.onAction(ShoppingListAction.OnRefresh)
        assertThat(state).isEqualTo(ShoppingListState(list = list, isRefreshing = true))

        hold.complete(Unit)
        assertThat(state).isEqualTo(ShoppingListState(list = list, error = DataError.Timeout))
    }

    @Test
    fun check_isShownBeforeItIsSaved_andStaysAfter() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.holdSave = hold

        check(lentils.id, true)
        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(isChecked(onion.id)).isFalse()

        hold.complete(Unit)
        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(repository.checks).containsExactly(lentils.id to true)
        assertThat(events).isEmpty()
    }

    @Test
    fun manualItem_canBeCheckedToo() {
        showList()
        check(paper.id, false)
        assertThat(isChecked(paper.id)).isFalse()
        assertThat(isChecked(lentils.id)).isFalse()
        check(paper.id, true)
        assertThat(isChecked(paper.id)).isTrue()
    }

    @Test
    fun aSavedCheckMark_givesWayToTheLoadedList() {
        showList()
        check(lentils.id, true)
        showList()
        assertThat(isChecked(lentils.id)).isFalse()
    }

    @Test
    fun failedCheck_isTakenBack_andSaysSo() {
        showList()
        repository.checking = Result.Error(DataError.NoConnection)

        check(lentils.id, true)

        assertThat(isChecked(lentils.id)).isFalse()
        assertThat(events).containsExactly(ShoppingListEvent.CheckFailed)
        assertThat(repository.listCalls).isEqualTo(1)
    }

    @Test
    fun checkingAnItemThatIsGone_loadsTheListAgain() {
        showList()
        repository.checking = Result.Error(DataError.NotFound)
        repository.list = Result.Success(shoppingList(emptyList(), paper))

        check(lentils.id, true)

        assertThat(state.list!!.items).containsExactly(paper)
        assertThat(events).containsExactly(ShoppingListEvent.CheckFailed)
    }

    @Test
    fun quickTapsOnOneItem_areSavedInOrder_andTheLastOneWins() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.holdSave = hold

        check(lentils.id, true)
        check(lentils.id, false)
        assertThat(isChecked(lentils.id)).isFalse()
        assertThat(repository.checks).containsExactly(lentils.id to true)

        hold.complete(Unit)
        assertThat(repository.checks).containsExactly(lentils.id to true, lentils.id to false)
        assertThat(isChecked(lentils.id)).isFalse()
    }

    @Test
    fun checkingSeveralItems_showsThemTogether_andSavesEach() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.holdSave = hold

        viewModel.onAction(ShoppingListAction.OnCheckedChange(listOf(lentils.id, onion.id), true))
        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(isChecked(onion.id)).isTrue()

        viewModel.onAction(ShoppingListAction.OnRefresh)
        hold.complete(Unit)
        assertThat(repository.checks).containsExactly(lentils.id to true, onion.id to true)
        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(isChecked(onion.id)).isTrue()
        assertThat(events).isEmpty()
    }

    @Test
    fun whenOneOfSeveralFails_onlyThatOneIsTakenBack() {
        showList()
        repository.checkingOf[onion.id] = Result.Error(DataError.NoConnection)

        viewModel.onAction(ShoppingListAction.OnCheckedChange(listOf(lentils.id, onion.id), true))

        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(isChecked(onion.id)).isFalse()
        assertThat(events).containsExactly(ShoppingListEvent.CheckFailed)
    }

    @Test
    fun whenSeveralFail_oneTapSaysItOnce_andTheNextTapAgain() {
        showList()
        repository.checking = Result.Error(DataError.NoConnection)

        viewModel.onAction(ShoppingListAction.OnCheckedChange(listOf(lentils.id, onion.id), true))
        assertThat(isChecked(lentils.id)).isFalse()
        assertThat(isChecked(onion.id)).isFalse()
        assertThat(events).containsExactly(ShoppingListEvent.CheckFailed)

        check(lentils.id, true)
        assertThat(events).containsExactly(ShoppingListEvent.CheckFailed, ShoppingListEvent.CheckFailed)
    }

    @Test
    fun loadDuringACheck_doesNotTakeTheCheckMarkBack() {
        showList()
        val hold = CompletableDeferred<Unit>()
        repository.holdSave = hold
        check(lentils.id, true)

        viewModel.onAction(ShoppingListAction.OnRefresh)
        assertThat(isChecked(lentils.id)).isTrue()

        hold.complete(Unit)
        assertThat(isChecked(lentils.id)).isTrue()
    }

    @Test
    fun loadThatStartedBeforeACheckWasSaved_startsAgain() {
        showList()
        val slow = CompletableDeferred<Unit>()
        repository.holdList = slow
        viewModel.onAction(ShoppingListAction.OnRefresh)
        repository.holdList = null
        repository.list = Result.Success(shoppingList(list.recipes, lentils.copy(checked = true), onion, paper))

        check(lentils.id, true)
        slow.complete(Unit)

        assertThat(repository.listCalls).isEqualTo(3)
        assertThat(isChecked(lentils.id)).isTrue()
        assertThat(state.isRefreshing).isFalse()
    }

    @Test
    fun addedItem_closesTheSheet_andIsOnTheList() {
        showList()
        val milk = manualItem(4, "Tej")
        repository.adding = Result.Success(milk)
        viewModel.onAction(ShoppingListAction.OnAddClick)
        assertThat(state.isAddSheetOpen).isTrue()

        viewModel.onAction(ShoppingListAction.OnAddConfirm("  Tej "))

        assertThat(repository.added).containsExactly("Tej")
        assertThat(state).isEqualTo(ShoppingListState(list = list.copy(items = list.items + milk)))
    }

    @Test
    fun failedAdd_keepsTheSheetWithTheReason_andOpeningItAgainForgetsIt() {
        showList()
        repository.adding = Result.Error(DataError.LimitReached)
        viewModel.onAction(ShoppingListAction.OnAddClick)
        viewModel.onAction(ShoppingListAction.OnAddConfirm("Tej"))
        assertThat(state)
            .isEqualTo(ShoppingListState(list = list, isAddSheetOpen = true, addError = DataError.LimitReached))
        assertThat(state.addError).isEqualTo(DataError.LimitReached)

        viewModel.onAction(ShoppingListAction.OnAddDismiss)
        viewModel.onAction(ShoppingListAction.OnAddClick)
        assertThat(state).isEqualTo(ShoppingListState(list = list, isAddSheetOpen = true))
    }

    @Test
    fun blankItem_andASecondTapWhileAdding_addNothing() {
        showList()
        viewModel.onAction(ShoppingListAction.OnAddConfirm("   "))
        assertThat(repository.added).isEmpty()

        repository.holdSave = CompletableDeferred()
        viewModel.onAction(ShoppingListAction.OnAddConfirm("Tej"))
        viewModel.onAction(ShoppingListAction.OnAddConfirm("Tej"))
        assertThat(repository.added).containsExactly("Tej")
    }

    @Test
    fun removingTheCheckedOnes_removesOnlyCheckedManualItems() {
        val milk = manualItem(4, "Tej")
        val checkedOnion = onion.copy(checked = true)
        showList(shoppingList(list.recipes, checkedOnion, paper, milk))

        viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick)

        assertThat(repository.removed).containsExactly(setOf(paper.id))
        assertThat(state.list!!.items).containsExactly(checkedOnion, milk)
        assertThat(state.isRemoving).isFalse()
    }

    @Test
    fun withNothingChecked_removingDoesNothing() {
        showList(shoppingList(list.recipes, lentils.copy(checked = true), manualItem(4, "Tej")))
        viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick)
        assertThat(repository.removed).isEmpty()
        assertThat(state.isRemoving).isFalse()
    }

    @Test
    fun aSecondTapWhileRemoving_removesNothingMore() {
        showList()
        val hold = CompletableDeferred<Unit>().also { repository.holdSave = it }
        repeat(2) { viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick) }
        assertThat(state).isEqualTo(ShoppingListState(list = list, isRemoving = true))
        hold.complete(Unit)
        assertThat(repository.removed).containsExactly(setOf(paper.id))
        assertThat(state.list!!.items).containsExactly(lentils, onion)
        assertThat(state.isRemoving).isFalse()
    }

    @Test
    fun removing_waitsForTheCheckMarkThatIsBeingSaved() {
        val milk = manualItem(4, "Tej")
        showList(shoppingList(emptyList(), milk))
        val hold = CompletableDeferred<Unit>().also { repository.holdSave = it }
        check(milk.id, true)
        viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick)
        assertThat(repository.removed).isEmpty()
        hold.complete(Unit)
        assertThat(repository.removed).containsExactly(setOf(milk.id))
        assertThat(state.list!!.items).isEmpty()
    }

    @Test
    fun adding_waitsForTheAnswer() {
        showList()
        repository.adding = Result.Success(manualItem(4, "Tej"))
        val hold = CompletableDeferred<Unit>().also { repository.holdSave = it }
        viewModel.onAction(ShoppingListAction.OnAddConfirm("Tej"))
        assertThat(state).isEqualTo(ShoppingListState(list = list, isAdding = true))
        hold.complete(Unit)
        assertThat(state.list!!.items.last().id).isEqualTo(shoppingItemId(4))
    }

    @Test
    fun failedRemoval_keepsTheItems_andSaysSo() {
        showList()
        repository.removal = Result.Error(DataError.Server)

        viewModel.onAction(ShoppingListAction.OnRemoveCheckedClick)

        assertThat(state).isEqualTo(ShoppingListState(list = list))
        assertThat(events).containsExactly(ShoppingListEvent.RemoveFailed)
    }
}
