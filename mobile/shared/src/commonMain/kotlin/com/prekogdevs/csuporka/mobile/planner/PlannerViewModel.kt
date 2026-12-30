package com.prekogdevs.csuporka.mobile.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @property plan the plan of the last successful load; `null` before the first one.
 * @property isRefreshing whether the running load was started by pulling the week down.
 * @property error why the last load failed; `null` when it succeeded.
 */
internal data class PlannerState(
    val plan: Plan? = null,
    val isRefreshing: Boolean = false,
    val error: DataError? = null,
)

internal sealed interface PlannerAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : PlannerAction
    data object OnRefresh : PlannerAction
    data object OnRetryClick : PlannerAction
}

/** It loads on [PlannerAction.OnShow] and not when it is created, so opening the screen loads once. */
internal class PlannerViewModel(private val repository: PlanRepository) : ViewModel() {

    private val _state = MutableStateFlow(PlannerState())
    val state = _state.asStateFlow()

    private var loading: Job? = null

    fun onAction(action: PlannerAction) {
        when (action) {
            PlannerAction.OnShow, PlannerAction.OnRetryClick -> load(isRefreshing = false)
            PlannerAction.OnRefresh -> load(isRefreshing = true)
        }
    }

    private fun load(isRefreshing: Boolean) {
        loading?.cancel()
        // With a plan on the screen, the message of a failed reload stays until a reload succeeds.
        _state.update { it.copy(isRefreshing = isRefreshing, error = if (it.plan == null) null else it.error) }
        loading = viewModelScope.launch {
            repository.getPlan()
                .onSuccess { plan -> _state.update { PlannerState(plan = plan) } }
                .onFailure { error -> _state.update { it.copy(isRefreshing = false, error = error) } }
        }
    }
}
