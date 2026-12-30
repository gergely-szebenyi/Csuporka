package com.prekogdevs.csuporka.mobile.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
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
 * @property isDescriptionOpen whether the description is a field to type in, not a folded row.
 * @property saveError why the last save failed; `null` while saving.
 * @property savedName the name of the existing recipe, without what was typed since.
 */
internal data class RecipeFormState(
    val fields: RecipeFormFields? = null,
    val loadError: DataError? = null,
    val showsProblems: Boolean = false,
    val isDescriptionOpen: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: DataError? = null,
    val isDiscardDialogOpen: Boolean = false,
    val savedName: String = "",
    val isDeleteDialogOpen: Boolean = false,
    val isDeleting: Boolean = false,
    val hasDeleteFailed: Boolean = false,
) {
    /** While it saves or deletes, it can start neither. */
    val isBusy: Boolean get() = isSaving || isDeleting
}

internal sealed interface RecipeFormAction {
    data object OnRetryClick : RecipeFormAction
    data object OnSaveClick : RecipeFormAction
    data object OnDescriptionClick : RecipeFormAction

    /** The X or back. */
    data object OnCloseClick : RecipeFormAction
    data object OnDiscardCancel : RecipeFormAction
    data object OnDiscardConfirm : RecipeFormAction
    data object OnDeleteClick : RecipeFormAction
    data object OnDeleteCancel : RecipeFormAction
    data object OnDeleteConfirm : RecipeFormAction
}

internal sealed interface RecipeFormEvent {
    /** The recipe is saved, or the user leaves without saving. */
    data object Closed : RecipeFormEvent

    /** A save was refused because of a problem at [place]. */
    data class ProblemFound(val place: ProblemPlace) : RecipeFormEvent

    /** Saving or deleting failed, which the top of the form says. */
    data object Failed : RecipeFormEvent

    /** The recipe does not exist any more: the user deleted it, or somebody else did before. */
    data object Deleted : RecipeFormEvent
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
            RecipeFormAction.OnDescriptionClick -> _state.update { it.copy(isDescriptionOpen = true) }
            RecipeFormAction.OnCloseClick -> close()
            RecipeFormAction.OnDiscardCancel -> _state.update { it.copy(isDiscardDialogOpen = false) }
            RecipeFormAction.OnDiscardConfirm -> {
                _state.update { it.copy(isDiscardDialogOpen = false) }
                _events.trySend(RecipeFormEvent.Closed)
            }
            RecipeFormAction.OnDeleteClick -> _state.update { it.copy(isDeleteDialogOpen = !it.isBusy) }
            RecipeFormAction.OnDeleteCancel -> _state.update { it.copy(isDeleteDialogOpen = false) }
            RecipeFormAction.OnDeleteConfirm -> delete()
        }
    }

    private fun load() {
        if (recipeId == null) return
        _state.update { it.copy(loadError = null) }
        viewModelScope.launch {
            repository.getRecipe(recipeId)
                .onSuccess { recipe -> _state.update { it.copy(fields = RecipeFormFields(recipe), savedName = recipe.name) } }
                .onFailure { error -> _state.update { it.copy(loadError = error) } }
        }
    }

    private fun save() {
        val fields = _state.value.fields ?: return
        if (_state.value.isBusy) return
        val problems = fields.problems()
        val first = problems.first
        if (first != null) {
            // A folded description would hide its error.
            _state.update {
                it.copy(showsProblems = true, isDescriptionOpen = it.isDescriptionOpen || problems.description != null)
            }
            _events.trySend(RecipeFormEvent.ProblemFound(first))
            return
        }
        _state.update { it.copy(isSaving = true, saveError = null, hasDeleteFailed = false) }
        viewModelScope.launch {
            val draft = fields.toDraft()
            val result = if (recipeId == null) repository.createRecipe(draft) else repository.updateRecipe(recipeId, draft)
            result
                // It stays "saving" while the form closes, so a late tap cannot save again.
                .onSuccess { _events.send(RecipeFormEvent.Closed) }
                .onFailure { error ->
                    _state.update { it.copy(isSaving = false, saveError = error) }
                    _events.send(RecipeFormEvent.Failed)
                }
        }
    }

    private fun delete() {
        if (recipeId == null || _state.value.isBusy) return
        _state.update {
            it.copy(isDeleteDialogOpen = false, isDeleting = true, saveError = null, hasDeleteFailed = false)
        }
        viewModelScope.launch {
            val result = repository.deleteRecipe(recipeId)
            if (result is Result.Error && result.error != DataError.NotFound) {
                _state.update { it.copy(isDeleting = false, hasDeleteFailed = true) }
                _events.send(RecipeFormEvent.Failed)
            } else {
                _events.send(RecipeFormEvent.Deleted)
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
