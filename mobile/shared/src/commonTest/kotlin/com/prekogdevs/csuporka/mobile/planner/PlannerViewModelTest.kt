package com.prekogdevs.csuporka.mobile.planner

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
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
import kotlinx.datetime.LocalDate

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

    private val friday = LocalDate(2026, 12, 4)
    private val lastWeek = plan(SATURDAY, friday to summaries("Tejfölös hal").single())
    private val withPast = PlannerState(week, past = lastWeek.entries, pastFrom = LocalDate(2026, 11, 28))

    private fun showPast() {
        showWeek()
        repository.past = Result.Success(lastWeek)
        viewModel.onAction(PlannerAction.OnEarlierClick)
    }

    @Test
    fun earlier_addsSevenDaysWithEachTap() {
        showPast()
        assertThat(state).isEqualTo(withPast)

        val older = plan(SATURDAY, LocalDate(2026, 11, 22) to summaries("Lecsó").single())
        repository.past = Result.Success(older)
        viewModel.onAction(PlannerAction.OnEarlierClick)

        assertThat(state).isEqualTo(withPast.copy(past = older.entries + lastWeek.entries, pastFrom = LocalDate(2026, 11, 21)))
        assertThat(repository.ranges).containsExactly(
            LocalDate(2026, 11, 28) to friday,
            LocalDate(2026, 11, 21) to LocalDate(2026, 11, 27),
        )
    }

    @Test
    fun earlier_beforeTheFirstPlanOrWhileLoading_doesNothing() {
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(repository.calls).isEqualTo(0)

        showWeek()
        repository.hold = CompletableDeferred()
        viewModel.onAction(PlannerAction.OnEarlierClick)
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(state).isEqualTo(PlannerState(week, isLoadingPast = true))
        assertThat(repository.ranges.size).isEqualTo(1)
    }

    @Test
    fun failedEarlier_keepsTheWeek_andTheSameTapTriesAgain() {
        showWeek()
        repository.past = Result.Error(DataError.NoConnection)
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(state).isEqualTo(PlannerState(week, hasPastFailed = true))

        repository.past = Result.Success(lastWeek)
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(state).isEqualTo(withPast)
    }

    @Test
    fun reload_coversThePastDaysShown_andChangesEverythingAtOnce() {
        showPast()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.plan = Result.Success(changedWeek)
        repository.past = Result.Success(plan(SATURDAY))
        viewModel.onAction(PlannerAction.OnShow)
        assertThat(state).isEqualTo(withPast)

        hold.complete(Unit)
        assertThat(state).isEqualTo(withPast.copy(plan = changedWeek, past = emptyList()))
        assertThat(repository.ranges.last()).isEqualTo(LocalDate(2026, 11, 28) to friday)
    }

    @Test
    fun earlier_isLoadingUntilTheAnswer() {
        showWeek()
        repository.past = Result.Error(DataError.Timeout)
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(state.hasPastFailed).isFalse()

        hold.complete(Unit)

        assertThat(state.hasPastFailed).isTrue()
        assertThat(state.isLoadingPast).isFalse()
    }

    @Test
    fun reload_waitsForThePastDaysToo() {
        showPast()
        repository.plan = Result.Success(changedWeek)
        val hold = CompletableDeferred<Unit>().also { repository.holdPast = it }
        viewModel.onAction(PlannerAction.OnRefresh)
        assertThat(state.isRefreshing).isTrue()
        assertThat(state.plan).isEqualTo(week)

        hold.complete(Unit)

        assertThat(state).isEqualTo(withPast.copy(plan = changedWeek))
        assertThat(state.isRefreshing).isFalse()
    }

    @Test
    fun reloadThatFailsForThePast_changesNothing() {
        showPast()
        repository.plan = Result.Success(changedWeek)
        repository.past = Result.Error(DataError.Timeout)
        viewModel.onAction(PlannerAction.OnRefresh)
        assertThat(state).isEqualTo(withPast.copy(error = DataError.Timeout))
    }

    @Test
    fun earlierDuringAReload_waitsForIt() {
        showPast()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        viewModel.onAction(PlannerAction.OnShow)
        viewModel.onAction(PlannerAction.OnEarlierClick)
        assertThat(state).isEqualTo(withPast.copy(isLoadingPast = true))
        assertThat(repository.ranges.size).isEqualTo(1)

        hold.complete(Unit)
        assertThat(state.pastFrom).isEqualTo(LocalDate(2026, 11, 21))
        assertThat(state.isLoadingPast).isEqualTo(false)
    }

    @Test
    fun reloadDuringEarlier_dropsTheOlderDays() {
        showWeek()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        viewModel.onAction(PlannerAction.OnEarlierClick)
        repository.hold = null
        viewModel.onAction(PlannerAction.OnShow)
        hold.complete(Unit)
        assertThat(state).isEqualTo(PlannerState(week))
    }
}
