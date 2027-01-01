package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.lazy.LazyListState
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsTest {

    private val repository = FakeNotificationRepository()
    private val push = PushMessages()
    private val on = NotificationSettings()
    private val off = NotificationSettings(isEnabled = false)

    private lateinit var scope: CoroutineScope
    private val events = mutableListOf<NotificationSettingsEvent>()

    @BeforeTest
    fun setUp() {
        val dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        scope = CoroutineScope(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun shownSettings() = NotificationSettingsViewModel(repository).also { viewModel ->
        scope.launch { viewModel.events.collect { events += it } }
        viewModel.onAction(NotificationSettingsAction.OnShow)
    }

    @Test
    fun byDefault_theReminderIsOnAtTen() = runTest {
        assertThat(InMemoryNotificationRepository().getSettings())
            .isEqualTo(Result.Success(NotificationSettings(isEnabled = true, time = LocalTime(10, 0))))
    }

    @Test
    fun inMemoryRepository_keepsTheSettings() = runTest {
        val inMemory = InMemoryNotificationRepository()
        assertThat(inMemory.saveSettings(off)).isEqualTo(Result.Success(Unit))
        assertThat(inMemory.registerDevice("id")).isEqualTo(Result.Success(Unit))
        assertThat(inMemory.getSettings()).isEqualTo(Result.Success(off))
    }

    @Test
    fun clock_padsOnlyTheMinute() {
        assertThat(LocalTime(8, 5).asClock()).isEqualTo("8:05")
        assertThat(LocalTime(10, 0).asClock()).isEqualTo("10:00")
    }

    @Test
    fun notNow_turnsTheReminderOff_andKeepsItsTime() {
        val time = LocalTime(7, 30)
        repository.settings = Result.Success(NotificationSettings(time = time))
        ReminderViewModel(repository, push).onNotNow()
        assertThat(repository.saves).containsExactly(NotificationSettings(isEnabled = false, time = time))
    }

    @Test
    fun notNow_waitsForTheSettingsAndForTheSave() {
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        ReminderViewModel(repository, push).onNotNow()
        assertThat(repository.saves).isEmpty()
        hold.complete(Unit)
        assertThat(repository.saves.single().isEnabled).isFalse()
    }

    @Test
    fun notNow_whenTheSettingsCannotBeRead_overwritesNothing() {
        repository.settings = Result.Error(DataError.NoConnection)
        ReminderViewModel(repository, push).onNotNow()
        assertThat(repository.saves).isEmpty()
    }

    @Test
    fun device_isRegisteredInEachSession_andUnderEachNewId() {
        ReminderViewModel(repository, push)
        assertThat(repository.devices).isEmpty()
        push.onRegistered("first")
        push.onRegistered("second")
        assertThat(repository.devices).containsExactly("first", "second")

        ReminderViewModel(repository, push)
        assertThat(repository.devices).containsExactly("first", "second", "second")
    }

    @Test
    fun tap_waitsUntilSomebodyCollectsIt() = runTest {
        push.onTap()
        assertThat(push.taps.first()).isEqualTo(Unit)
    }

    @Test
    fun failedLoad_isShown_andCanBeTriedAgain() {
        repository.settings = Result.Error(DataError.Timeout)
        val viewModel = shownSettings()
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(error = DataError.Timeout))
        assertThat(viewModel.state.value.error).isEqualTo(DataError.Timeout)
        repository.settings = Result.Success(on)
        viewModel.onAction(NotificationSettingsAction.OnRetryClick)
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(on))
    }

    @Test
    fun aNewLoad_stopsTheRunningOne() {
        val first = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.settings = Result.Error(DataError.Timeout)
        val viewModel = shownSettings()
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState())
        val second = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.settings = Result.Success(on)
        viewModel.onAction(NotificationSettingsAction.OnRetryClick)
        second.complete(Unit)
        first.complete(Unit)
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(on))
    }

    @Test
    fun settingsOnTheScreen_areNotLoadedAgain() {
        val viewModel = shownSettings()
        repository.settings = Result.Error(DataError.Timeout)
        viewModel.onAction(NotificationSettingsAction.OnShow)
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(on))
    }

    @Test
    fun beforeTheSettingsAreLoaded_aChangeDoesNothing() {
        repository.settings = Result.Error(DataError.Timeout)
        val viewModel = shownSettings()
        viewModel.onAction(NotificationSettingsAction.OnEnabledChange(false))
        viewModel.onAction(NotificationSettingsAction.OnTimeSave(LocalTime(8, 35)))
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(error = DataError.Timeout))
        assertThat(repository.saves).isEmpty()
    }

    @Test
    fun failedSave_goesBackToTheLastSavedSettings() {
        val viewModel = shownSettings()
        viewModel.onAction(NotificationSettingsAction.OnEnabledChange(false))
        repository.saveAnswer = Result.Error(DataError.NoConnection)
        viewModel.onAction(NotificationSettingsAction.OnTimeSave(LocalTime(8, 35)))
        assertThat(viewModel.state.value.settings).isEqualTo(off)
        assertThat(events).containsExactly(NotificationSettingsEvent.Saved, NotificationSettingsEvent.SaveFailed)
    }

    @Test
    fun whenTwoChangesFail_onlyTheLaterOneSaysIt() {
        val viewModel = shownSettings()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.saveAnswer = Result.Error(DataError.NoConnection)
        viewModel.onAction(NotificationSettingsAction.OnEnabledChange(false))
        viewModel.onAction(NotificationSettingsAction.OnTimeSave(LocalTime(8, 35)))
        hold.complete(Unit)
        assertThat(viewModel.state.value.settings).isEqualTo(on)
        assertThat(events).containsExactly(NotificationSettingsEvent.SaveFailed)
    }

    @Test
    fun timeWheel_countsARowFromItsHalf() {
        assertThat(LazyListState(5, 0).middleRow(rowHeightPx = 100f)).isEqualTo(5 + ROWS_BESIDE)
        assertThat(LazyListState(5, 49).middleRow(rowHeightPx = 100f)).isEqualTo(5 + ROWS_BESIDE)
        assertThat(LazyListState(5, 51).middleRow(rowHeightPx = 100f)).isEqualTo(6 + ROWS_BESIDE)
    }

    @Test
    fun switch_changesAtOnce_andGoesBackWhenSavingFails() {
        val viewModel = shownSettings()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.saveAnswer = Result.Error(DataError.NoConnection)

        viewModel.onAction(NotificationSettingsAction.OnEnabledChange(false))
        assertThat(viewModel.state.value.settings).isEqualTo(off)
        assertThat(events).isEmpty()

        hold.complete(Unit)
        assertThat(viewModel.state.value.settings).isEqualTo(on)
        assertThat(events).containsExactly(NotificationSettingsEvent.SaveFailed)
    }

    @Test
    fun failureOfAnOlderChange_doesNotTouchTheNewerOne() {
        val viewModel = shownSettings()
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.saveAnswer = Result.Error(DataError.NoConnection)
        viewModel.onAction(NotificationSettingsAction.OnEnabledChange(false))
        repository.saveAnswer = Result.Success(Unit)
        val time = LocalTime(8, 35)
        viewModel.onAction(NotificationSettingsAction.OnTimeSave(time))

        hold.complete(Unit)

        assertThat(viewModel.state.value.settings).isEqualTo(off.copy(time = time))
        assertThat(repository.settings).isEqualTo(Result.Success(off.copy(time = time)))
        assertThat(events).containsExactly(NotificationSettingsEvent.Saved)
    }

    @Test
    fun timeSheet_savesOnlyWhenAsked() {
        val viewModel = shownSettings()
        viewModel.onAction(NotificationSettingsAction.OnTimeClick)
        assertThat(viewModel.state.value.isTimeSheetOpen).isTrue()
        viewModel.onAction(NotificationSettingsAction.OnTimeDismiss)
        assertThat(viewModel.state.value.isTimeSheetOpen).isFalse()
        assertThat(repository.saves).isEmpty()

        viewModel.onAction(NotificationSettingsAction.OnTimeClick)
        viewModel.onAction(NotificationSettingsAction.OnTimeSave(LocalTime(8, 35)))
        assertThat(viewModel.state.value).isEqualTo(NotificationSettingsState(on.copy(time = LocalTime(8, 35))))
        assertThat(repository.saves).containsExactly(on.copy(time = LocalTime(8, 35)))
        assertThat(events).containsExactly(NotificationSettingsEvent.Saved)
    }
}
