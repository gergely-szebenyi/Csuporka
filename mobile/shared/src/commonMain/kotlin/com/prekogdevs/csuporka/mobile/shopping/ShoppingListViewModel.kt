package com.prekogdevs.csuporka.mobile.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * @property list the list with the user's own check marks, also those that are still being saved;
 *   `null` before the first successful load.
 * @property isRefreshing whether the running load was started by pulling the list down.
 * @property error why the last load failed; `null` when it succeeded.
 * @property addError why the last manual item could not be added; `null` while adding.
 * @property isRemoving whether the checked manual items are being deleted.
 */
internal data class ShoppingListState(
    val list: ShoppingList? = null,
    val isRefreshing: Boolean = false,
    val error: DataError? = null,
    val isAddSheetOpen: Boolean = false,
    val isAdding: Boolean = false,
    val addError: DataError? = null,
    val isRemoving: Boolean = false,
)

internal sealed interface ShoppingListAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : ShoppingListAction
    data object OnRefresh : ShoppingListAction
    data object OnRetryClick : ShoppingListAction

    /** A tap on a row, which stands for all the items [ids]. */
    data class OnCheckedChange(val ids: List<ShoppingItemId>, val checked: Boolean) : ShoppingListAction

    /** Opens the sheet for a new manual item. */
    data object OnAddClick : ShoppingListAction
    data object OnAddDismiss : ShoppingListAction
    data class OnAddConfirm(val text: String) : ShoppingListAction
    data object OnRemoveCheckedClick : ShoppingListAction
}

internal sealed interface ShoppingListEvent {
    /** At least one check mark of a tap could not be saved, and its item is back as it was. */
    data object CheckFailed : ShoppingListEvent
    data object RemoveFailed : ShoppingListEvent
}

/**
 * It loads on [ShoppingListAction.OnShow]. A check mark is shown at once and saved in the
 * background; until it is saved, no loaded list overwrites it.
 */
internal class ShoppingListViewModel(private val repository: ShoppingListRepository) : ViewModel() {

    private val _state = MutableStateFlow(ShoppingListState())
    val state = _state.asStateFlow()

    private val _events = Channel<ShoppingListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** The list as the backend has it, as far as the app knows. */
    private var saved: ShoppingList? = null

    /** The newest check mark of each item that is still being saved. */
    private val unsaved = mutableMapOf<ShoppingItemId, CheckMark>()

    /** Saves the check marks of one item one after the other, so the last one wins. */
    private val saving = mutableMapOf<ShoppingItemId, Mutex>()

    private var loading: Job? = null

    fun onAction(action: ShoppingListAction) {
        when (action) {
            ShoppingListAction.OnShow, ShoppingListAction.OnRetryClick -> load(isRefreshing = false)
            ShoppingListAction.OnRefresh -> load(isRefreshing = true)
            is ShoppingListAction.OnCheckedChange -> check(action.ids, action.checked)
            ShoppingListAction.OnAddClick -> _state.update { it.copy(isAddSheetOpen = true, addError = null) }
            ShoppingListAction.OnAddDismiss -> _state.update { it.copy(isAddSheetOpen = false) }
            is ShoppingListAction.OnAddConfirm -> add(action.text.trim())
            ShoppingListAction.OnRemoveCheckedClick -> removeChecked()
        }
    }

    private fun load(isRefreshing: Boolean) {
        loading?.cancel()
        // With a list on the screen, the message of a failed reload stays until a reload succeeds.
        _state.update { it.copy(isRefreshing = isRefreshing, error = if (it.list == null) null else it.error) }
        loading = viewModelScope.launch {
            repository.getShoppingList()
                .onSuccess { list ->
                    _state.update { it.copy(isRefreshing = false, error = null) }
                    show(list)
                }
                .onFailure { error -> _state.update { it.copy(isRefreshing = false, error = error) } }
        }
    }

    private fun check(ids: List<ShoppingItemId>, checked: Boolean) {
        val marks = ids.associateWith { CheckMark(checked) }
        unsaved += marks
        show(saved)
        var hasFailed = false
        marks.forEach { (id, mark) ->
            viewModelScope.launch {
                saving.getOrPut(id) { Mutex() }.withLock { repository.setChecked(id, checked) }
                    .onSuccess {
                        forget(id, mark)
                        change { list -> list.copy(items = list.items.map { if (it.id == id) it.withChecked(checked) else it }) }
                    }
                    .onFailure { error ->
                        forget(id, mark)
                        show(saved)
                        // One tap says it once, however many of its items fail.
                        if (!hasFailed) {
                            hasFailed = true
                            _events.send(ShoppingListEvent.CheckFailed)
                        }
                        if (error == DataError.NotFound) load(isRefreshing = false)
                    }
            }
        }
    }

    private fun add(text: String) {
        if (text.isEmpty() || _state.value.isAdding) return
        _state.update { it.copy(isAdding = true, addError = null) }
        viewModelScope.launch {
            repository.addManualItem(text)
                .onSuccess { item ->
                    _state.update { it.copy(isAdding = false, isAddSheetOpen = false) }
                    change { list -> list.copy(items = list.items + item) }
                }
                .onFailure { error -> _state.update { it.copy(isAdding = false, addError = error) } }
        }
    }

    private fun removeChecked() {
        val ids = _state.value.list?.items.orEmpty()
            .filter { it is ShoppingItem.Manual && it.checked }
            .mapTo(mutableSetOf()) { it.id }
        if (ids.isEmpty() || _state.value.isRemoving) return
        _state.update { it.copy(isRemoving = true) }
        viewModelScope.launch {
            // A check mark on its way would not find its item any more.
            ids.forEach { saving[it]?.withLock { } }
            repository.removeManualItems(ids)
                .onSuccess { change { list -> list.copy(items = list.items.filterNot { it.id in ids }) } }
                .onFailure { _events.send(ShoppingListEvent.RemoveFailed) }
            _state.update { it.copy(isRemoving = false) }
        }
    }

    /** Shows a change that the backend has saved. A load that is running may miss it, so it starts again. */
    private fun change(edit: (ShoppingList) -> ShoppingList) {
        show(saved?.let(edit))
        if (loading?.isActive == true) load(_state.value.isRefreshing)
    }

    private fun show(list: ShoppingList?) {
        saved = list
        val shown = list?.copy(items = list.items.map { item -> unsaved[item.id]?.let { item.withChecked(it.checked) } ?: item })
        _state.update { it.copy(list = shown) }
    }

    /** What one tap did to an item. Not a data class: two taps with the same result are still two. */
    private class CheckMark(val checked: Boolean)

    /** Forgets [mark], unless the item has a newer one. */
    private fun forget(id: ShoppingItemId, mark: CheckMark) {
        if (unsaved[id] === mark) unsaved.remove(id)
    }
}

private fun ShoppingItem.withChecked(checked: Boolean): ShoppingItem = when (this) {
    is ShoppingItem.FromRecipe -> copy(checked = checked)
    is ShoppingItem.Manual -> copy(checked = checked)
}
