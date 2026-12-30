package com.prekogdevs.csuporka.mobile.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.household.Household
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.map
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** @property invite `null` until it is loaded. */
internal data class InviteState(val invite: Invite? = null, val error: DataError? = null)

internal data class Invite(val code: InviteCode, val householdName: String)

internal sealed interface InviteAction {
    data object OnRetryClick : InviteAction
}

/** It loads when it is created. */
internal class InviteViewModel(private val households: HouseholdRepository) : ViewModel() {

    private val _state = MutableStateFlow(InviteState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: InviteAction) {
        when (action) {
            InviteAction.OnRetryClick -> load()
        }
    }

    private fun load() {
        _state.update { InviteState() }
        viewModelScope.launch {
            getInvite()
                .onSuccess { invite -> _state.update { InviteState(invite = invite) } }
                .onFailure { error -> _state.update { InviteState(error = error) } }
        }
    }

    private suspend fun getInvite(): Result<Invite, DataError> {
        val household = when (val result = households.getHousehold()) {
            is Result.Error -> return result
            is Result.Success -> result.data.household
        }
        return when (household) {
            // Only a shared household has an invite.
            is Household.Personal -> Result.Error(DataError.NotFound)
            is Household.Shared -> households.getInviteCode().map { Invite(it, household.name) }
        }
    }
}
