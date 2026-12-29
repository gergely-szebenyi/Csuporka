package com.prekogdevs.csuporka.mobile.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property fields what the form holds; `null` until the recipe to edit has loaded.
 * @property loadError why loading that recipe failed; `null` while loading and after success.
 * @property showsProblems whether the form shows its problems, from the first refused save on.
 * @property saveError why the last save failed; `null` while saving.
 */
internal data class RecipeFormState(
    val fields: RecipeFormFields? = null,
    val loadError: DataError? = null,
    val showsProblems: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: DataError? = null,
    val isDiscardDialogOpen: Boolean = false,
)

internal sealed interface RecipeFormAction {
    data object OnRetryClick : RecipeFormAction
    data object OnSaveClick : RecipeFormAction

    /** The X or back. */
    data object OnCloseClick : RecipeFormAction
    data object OnDiscardCancel : RecipeFormAction
    data object OnDiscardConfirm : RecipeFormAction
}

internal sealed interface RecipeFormEvent {
    /** The recipe is saved, or the user leaves without saving. */
    data object Closed : RecipeFormEvent

    /** A save was refused because of a problem at [place]. */
    data class ProblemFound(val place: ProblemPlace) : RecipeFormEvent

    data object SaveFailed : RecipeFormEvent
}

/** Edits the recipe [recipeId], or a new one when it is `null`. */
internal class RecipeFormViewModel(
    private val recipeId: RecipeId?,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeFormState(fields = if (recipeId == null) RecipeFormFields() else null))
    val state = _state.asStateFlow()

    private val _events = Channel<RecipeFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun onAction(action: RecipeFormAction) {
        when (action) {
            RecipeFormAction.OnRetryClick -> load()
            RecipeFormAction.OnSaveClick -> save()
            RecipeFormAction.OnCloseClick -> close()
            RecipeFormAction.OnDiscardCancel -> _state.update { it.copy(isDiscardDialogOpen = false) }
            RecipeFormAction.OnDiscardConfirm -> {
                _state.update { it.copy(isDiscardDialogOpen = false) }
                _events.trySend(RecipeFormEvent.Closed)
            }
        }
    }

    private fun load() {
        if (recipeId == null) return
        _state.update { it.copy(loadError = null) }
        viewModelScope.launch {
            repository.getRecipe(recipeId)
                .onSuccess { recipe -> _state.update { it.copy(fields = RecipeFormFields(recipe)) } }
                .onFailure { error -> _state.update { it.copy(loadError = error) } }
        }
    }

    private fun save() {
        val fields = _state.value.fields ?: return
        if (_state.value.isSaving) return
        val problem = fields.problems().first
        if (problem != null) {
            _state.update { it.copy(showsProblems = true) }
            _events.trySend(RecipeFormEvent.ProblemFound(problem))
            return
        }
        _state.update { it.copy(isSaving = true, saveError = null) }
        viewModelScope.launch {
            val draft = fields.toDraft()
            val result = if (recipeId == null) repository.createRecipe(draft) else repository.updateRecipe(recipeId, draft)
            result
                // It stays "saving" while the form closes, so a late tap cannot save again.
                .onSuccess { _events.send(RecipeFormEvent.Closed) }
                .onFailure { error ->
                    _state.update { it.copy(isSaving = false, saveError = error) }
                    _events.send(RecipeFormEvent.SaveFailed)
                }
        }
    }

    private fun close() {
        if (_state.value.fields?.hasChanged == true) {
            _state.update { it.copy(isDiscardDialogOpen = true) }
        } else {
            _events.trySend(RecipeFormEvent.Closed)
        }
    }
}
