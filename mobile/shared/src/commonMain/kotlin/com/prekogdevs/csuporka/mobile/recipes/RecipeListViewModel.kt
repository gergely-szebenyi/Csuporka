package com.prekogdevs.csuporka.mobile.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property recipes the recipes of the last successful load; `null` before the first one.
 * @property isRefreshing whether the running load was started by pulling the list down.
 * @property error why the last load failed; `null` when it succeeded.
 */
internal data class RecipeListState(
    val recipes: List<RecipeSummary>? = null,
    val isRefreshing: Boolean = false,
    val error: DataError? = null,
)

internal sealed interface RecipeListAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : RecipeListAction
    data object OnRefresh : RecipeListAction
    data object OnRetryClick : RecipeListAction
}

/** It loads on [RecipeListAction.OnShow] and not when it is created, so opening the screen loads once. */
internal class RecipeListViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _state = MutableStateFlow(RecipeListState())
    val state = _state.asStateFlow()

    private var loading: Job? = null

    fun onAction(action: RecipeListAction) {
        when (action) {
            RecipeListAction.OnShow, RecipeListAction.OnRetryClick -> load(isRefreshing = false)
            RecipeListAction.OnRefresh -> load(isRefreshing = true)
        }
    }

    private fun load(isRefreshing: Boolean) {
        loading?.cancel()
        // With a list on the screen, the message of a failed reload stays until a reload succeeds.
        _state.update { it.copy(isRefreshing = isRefreshing, error = if (it.recipes == null) null else it.error) }
        loading = viewModelScope.launch {
            repository.getRecipes()
                .onSuccess { recipes -> _state.update { RecipeListState(recipes = recipes) } }
                .onFailure { error -> _state.update { it.copy(isRefreshing = false, error = error) } }
        }
    }
}
