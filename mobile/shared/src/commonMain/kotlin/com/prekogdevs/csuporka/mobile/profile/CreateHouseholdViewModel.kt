package com.prekogdevs.csuporka.mobile.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** @property error why the household could not be created; `null` while creating it. */
internal data class CreateHouseholdState(val isCreating: Boolean = false, val error: DataError? = null)

internal sealed interface CreateHouseholdAction {
    data class OnCreateClick(val name: String) : CreateHouseholdAction
}

internal sealed interface CreateHouseholdEvent {
    data object Created : CreateHouseholdEvent
}

internal class CreateHouseholdViewModel(private val households: HouseholdRepository) : ViewModel() {

    private val _state = MutableStateFlow(CreateHouseholdState())
    val state = _state.asStateFlow()

    private val _events = Channel<CreateHouseholdEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: CreateHouseholdAction) {
        when (action) {
            is CreateHouseholdAction.OnCreateClick -> create(action.name.trim())
        }
    }

    private fun create(name: String) {
        if (name.length !in 1..HOUSEHOLD_NAME_MAX_LENGTH || _state.value.isCreating) return
        _state.update { CreateHouseholdState(isCreating = true) }
        viewModelScope.launch {
            households.createHousehold(name)
                // It stays "creating", so that a second tap while the screen closes does nothing.
                .onSuccess { _events.send(CreateHouseholdEvent.Created) }
                .onFailure { error -> _state.update { CreateHouseholdState(error = error) } }
        }
    }
}
