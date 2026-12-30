package com.prekogdevs.csuporka.mobile.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.onFailure
import com.prekogdevs.csuporka.mobile.domain.result.onSuccess
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalTime

/**
 * @property settings `null` before the first successful load.
 * @property error why the load failed; `null` when it succeeded or is running.
 */
internal data class NotificationSettingsState(
    val settings: NotificationSettings? = null,
    val error: DataError? = null,
    val isTimeSheetOpen: Boolean = false,
)

internal sealed interface NotificationSettingsAction {
    data object OnShow : NotificationSettingsAction
    data object OnRetryClick : NotificationSettingsAction
    data class OnEnabledChange(val isEnabled: Boolean) : NotificationSettingsAction
    data object OnTimeClick : NotificationSettingsAction
    data class OnTimeSave(val time: LocalTime) : NotificationSettingsAction
    data object OnTimeDismiss : NotificationSettingsAction
}

internal sealed interface NotificationSettingsEvent {
    /** The last change was not saved, and the screen shows the settings from before it. */
    data object SaveFailed : NotificationSettingsEvent

    data object Saved : NotificationSettingsEvent
}

/** A change shows at once and is saved behind the screen. */
internal class NotificationSettingsViewModel(private val notifications: NotificationRepository) : ViewModel() {

    private val _state = MutableStateFlow(NotificationSettingsState())
    val state = _state.asStateFlow()

    private val _events = Channel<NotificationSettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loading: Job? = null

    /** The settings as the repository knows them. */
    private var saved: NotificationSettings? = null
    private var lastChange = 0
    private val saving = Mutex()

    fun onAction(action: NotificationSettingsAction) {
        when (action) {
            NotificationSettingsAction.OnShow -> if (_state.value.settings == null) load()
            NotificationSettingsAction.OnRetryClick -> load()
            is NotificationSettingsAction.OnEnabledChange -> change { it.copy(isEnabled = action.isEnabled) }
            NotificationSettingsAction.OnTimeClick -> _state.update { it.copy(isTimeSheetOpen = true) }
            is NotificationSettingsAction.OnTimeSave -> {
                _state.update { it.copy(isTimeSheetOpen = false) }
                change { it.copy(time = action.time) }
            }
            NotificationSettingsAction.OnTimeDismiss -> _state.update { it.copy(isTimeSheetOpen = false) }
        }
    }

    private fun load() {
        loading?.cancel()
        _state.update { it.copy(error = null) }
        loading = viewModelScope.launch {
            notifications.getSettings()
                .onSuccess { settings ->
                    saved = settings
                    _state.update { it.copy(settings = settings) }
                }
                .onFailure { error -> _state.update { it.copy(error = error) } }
        }
    }

    private fun change(edit: (NotificationSettings) -> NotificationSettings) {
        val old = _state.value.settings ?: return
        val new = edit(old)
        if (new == old) return
        val change = ++lastChange
        _state.update { it.copy(settings = new) }
        viewModelScope.launch {
            // Leaving the screen must not lose the change.
            withContext(NonCancellable) {
                // One after the other, so that the newest change is the last one saved.
                saving.withLock {
                    notifications.saveSettings(new)
                        .onSuccess {
                            saved = new
                            _events.send(NotificationSettingsEvent.Saved)
                        }
                        .onFailure {
                            // A newer change holds all the settings, and it says itself if it fails.
                            if (change == lastChange) {
                                _state.update { it.copy(settings = saved) }
                                _events.send(NotificationSettingsEvent.SaveFailed)
                            }
                        }
                }
            }
        }
    }
}
