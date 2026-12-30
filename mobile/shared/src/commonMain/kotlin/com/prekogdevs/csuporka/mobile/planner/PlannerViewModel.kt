package com.prekogdevs.csuporka.mobile.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.map
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/**
 * @property plan the plan of the last successful load; `null` before the first one.
 * @property past the entries of the past days shown.
 * @property pastFrom the oldest past day shown; `null` while there is none.
 * @property isRefreshing whether the running load was started by pulling the week down.
 * @property error why the last load failed; `null` when it succeeded.
 * @property isLoadingPast whether older days are on their way.
 * @property hasPastFailed whether the last try to load older days failed.
 */
internal data class PlannerState(
    val plan: Plan? = null,
    val past: List<PlanEntry> = emptyList(),
    val pastFrom: LocalDate? = null,
    val isRefreshing: Boolean = false,
    val error: DataError? = null,
    val isLoadingPast: Boolean = false,
    val hasPastFailed: Boolean = false,
)

internal sealed interface PlannerAction {
    /** The screen appeared, for the first time or again. */
    data object OnShow : PlannerAction
    data object OnRefresh : PlannerAction
    data object OnRetryClick : PlannerAction

    /** The user wants to see older days. */
    data object OnEarlierClick : PlannerAction
}

/** It loads on [PlannerAction.OnShow] and not when it is created, so opening the screen loads once. */
internal class PlannerViewModel(private val repository: PlanRepository) : ViewModel() {

    private val _state = MutableStateFlow(PlannerState())
    val state = _state.asStateFlow()

    private var loading: Job? = null
    private var loadingPast: Job? = null

    fun onAction(action: PlannerAction) {
        when (action) {
            PlannerAction.OnShow, PlannerAction.OnRetryClick -> load(isRefreshing = false)
            PlannerAction.OnRefresh -> load(isRefreshing = true)
            PlannerAction.OnEarlierClick -> loadEarlier()
        }
    }

    /** Loads the planning window and the past days shown. The state changes when both are there. */
    private fun load(isRefreshing: Boolean) {
        loading?.cancel()
        loadingPast?.cancel()
        // With a plan on the screen, the message of a failed reload stays until a reload succeeds.
        _state.update {
            it.copy(isRefreshing = isRefreshing, error = if (it.plan == null) null else it.error, isLoadingPast = false)
        }
        val pastFrom = _state.value.pastFrom
        loading = viewModelScope.launch {
            getPlanWithPast(pastFrom)
                .onSuccess { (plan, past) ->
                    _state.update { it.copy(plan = plan, past = past, isRefreshing = false, error = null) }
                }
                .onFailure { error -> _state.update { it.copy(isRefreshing = false, error = error) } }
        }
    }

    /** The window comes first, because it tells which day is today. */
    private suspend fun getPlanWithPast(pastFrom: LocalDate?): Result<Pair<Plan, List<PlanEntry>>, DataError> {
        val plan = when (val result = repository.getPlan()) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        if (pastFrom == null) return Result.Success(plan to emptyList())
        return repository.getPlan(from = pastFrom, to = plan.today.minus(1, DateTimeUnit.DAY)).map { plan to it.entries }
    }

    private fun loadEarlier() {
        if (_state.value.plan == null || _state.value.isLoadingPast) return
        _state.update { it.copy(isLoadingPast = true, hasPastFailed = false) }
        val reload = loading
        loadingPast = viewModelScope.launch {
            // A running reload replaces the past days, so the older ones are added after it.
            reload?.join()
            val oldest = _state.value.run { pastFrom ?: plan?.today } ?: return@launch
            val from = oldest.minus(EARLIER_DAYS, DateTimeUnit.DAY)
            repository.getPlan(from = from, to = oldest.minus(1, DateTimeUnit.DAY))
                .onSuccess { older ->
                    _state.update { it.copy(past = older.entries + it.past, pastFrom = from, isLoadingPast = false) }
                }
                .onFailure { _state.update { it.copy(isLoadingPast = false, hasPastFailed = true) } }
        }
    }
}
