package com.prekogdevs.csuporka.mobile.planner

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.recipes.summaries
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModelTest {

    private val repository = FakePlanRepository()
    private val week = plan(SATURDAY, SATURDAY to summaries("Bableves").single())
    private val changedWeek = plan(SATURDAY, SATURDAY to summaries("Lecsó").single())

    private lateinit var viewModel: PlannerViewModel
    private val state get() = viewModel.state.value

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = PlannerViewModel(repository)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun showWeek() {
        repository.plan = Result.Success(week)
        viewModel.onAction(PlannerAction.OnShow)
    }

    @Test
    fun creatingIt_loadsNothing() {
        assertThat(repository.calls).isEqualTo(0)
        assertThat(state).isEqualTo(PlannerState())
    }

    @Test
    fun firstLoad_isLoadingAndThenShowsTheWeek() {
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        showWeek()
        assertThat(state).isEqualTo(PlannerState())

        hold.complete(Unit)

        assertThat(state).isEqualTo(PlannerState(plan = week))
    }

    @Test
    fun failedFirstLoad_showsTheError_andTryingAgainLoads() {
        repository.plan = Result.Error(DataError.NoConnection)
        viewModel.onAction(PlannerAction.OnShow)
        assertThat(state).isEqualTo(PlannerState(error = DataError.NoConnection))

        repository.plan = Result.Success(week)
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        viewModel.onAction(PlannerAction.OnRetryClick)
        assertThat(state).isEqualTo(PlannerState())

        hold.complete(Unit)
        assertThat(state).isEqualTo(PlannerState(plan = week))
    }

    @Test
    fun showingItAgain_keepsTheWeekWhileItReloads() {
        showWeek()
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        repository.plan = Result.Success(changedWeek)

        viewModel.onAction(PlannerAction.OnShow)
        assertThat(state).isEqualTo(PlannerState(plan = week))

        hold.complete(Unit)
        assertThat(state).isEqualTo(PlannerState(plan = changedWeek))
    }

    @Test
    fun pullingDown_isRefreshingUntilTheAnswer() {
        showWeek()
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold

        viewModel.onAction(PlannerAction.OnRefresh)
        assertThat(state).isEqualTo(PlannerState(plan = week, isRefreshing = true))

        hold.complete(Unit)
        assertThat(state).isEqualTo(PlannerState(plan = week))
    }

    @Test
    fun failedReload_keepsTheWeekWithTheError_untilAReloadSucceeds() {
        showWeek()
        repository.plan = Result.Error(DataError.Timeout)
        viewModel.onAction(PlannerAction.OnRefresh)
        assertThat(state).isEqualTo(PlannerState(plan = week, error = DataError.Timeout))

        repository.plan = Result.Success(changedWeek)
        viewModel.onAction(PlannerAction.OnShow)
        assertThat(state).isEqualTo(PlannerState(plan = changedWeek))
    }

    @Test
    fun newLoad_cancelsTheRunningOne() {
        val slow = CompletableDeferred<Unit>()
        repository.hold = slow
        repository.plan = Result.Success(changedWeek)
        viewModel.onAction(PlannerAction.OnShow)

        repository.hold = null
        showWeek()
        slow.complete(Unit)

        assertThat(repository.calls).isEqualTo(2)
        assertThat(state).isEqualTo(PlannerState(plan = week))
    }
}
