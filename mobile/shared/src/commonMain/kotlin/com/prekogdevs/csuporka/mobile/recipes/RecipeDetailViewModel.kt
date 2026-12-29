package com.prekogdevs.csuporka.mobile.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property recipe the loaded recipe; `null` before it arrives.
 * @property loadError why loading failed; `null` while loading and after success.
 */
internal data class RecipeDetailState(
    val recipe: Recipe? = null,
    val loadError: DataError? = null,
    val isDeleteDialogOpen: Boolean = false,
    val isDeleting: Boolean = false,
    val hasDeleteFailed: Boolean = false,
)

internal sealed interface RecipeDetailAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : RecipeDetailAction
    data object OnRetryClick : RecipeDetailAction
    data object OnDeleteClick : RecipeDetailAction
    data object OnDeleteCancel : RecipeDetailAction
    data object OnDeleteConfirm : RecipeDetailAction
}

internal sealed interface RecipeDetailEvent {
    /** The recipe does not exist any more: the user deleted it, or somebody else did before. */
    data object Deleted : RecipeDetailEvent
}

/** It loads on [RecipeDetailAction.OnShow], so the details are fresh after an edit too. */
internal class RecipeDetailViewModel(
    private val recipeId: RecipeId,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailState())
    val state = _state.asStateFlow()

    private val _events = Channel<RecipeDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loading: Job? = null

    fun onAction(action: RecipeDetailAction) {
        when (action) {
            RecipeDetailAction.OnShow, RecipeDetailAction.OnRetryClick -> load()
            RecipeDetailAction.OnDeleteClick -> _state.update { it.copy(isDeleteDialogOpen = true) }
            RecipeDetailAction.OnDeleteCancel -> _state.update { it.copy(isDeleteDialogOpen = false) }
            RecipeDetailAction.OnDeleteConfirm -> delete()
        }
    }

    private fun load() {
        loading?.cancel()
        _state.update { it.copy(loadError = null) }
        loading = viewModelScope.launch {
            repository.getRecipe(recipeId)
                .onSuccess { recipe -> _state.update { it.copy(recipe = recipe) } }
                .onFailure { error ->
                    _state.update {
                        // With a recipe on the screen, only its disappearance matters.
                        if (it.recipe != null && error != DataError.NotFound) it else it.copy(recipe = null, loadError = error)
                    }
                }
        }
    }

    private fun delete() {
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleteDialogOpen = false, isDeleting = true, hasDeleteFailed = false) }
        viewModelScope.launch {
            val result = repository.deleteRecipe(recipeId)
            if (result is Result.Error && result.error != DataError.NotFound) {
                _state.update { it.copy(isDeleting = false, hasDeleteFailed = true) }
            } else {
                _events.send(RecipeDetailEvent.Deleted)
            }
        }
    }
}
