package com.prekogdevs.csuporka.mobile.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** Lives as long as the session. It registers this device for the user, also when its ID changes. */
internal class ReminderViewModel(
    private val notifications: NotificationRepository,
    push: PushMessages,
) : ViewModel() {

    init {
        viewModelScope.launch {
            push.installationId.filterNotNull().collect { notifications.registerDevice(it) }
        }
    }

    /**
     * The user does not want the reminder now. A failure is not shown: without the permission this
     * device gets no reminder anyway.
     */
    fun onNotNow() {
        viewModelScope.launch {
            val settings = when (val result = notifications.getSettings()) {
                is Result.Error -> return@launch
                is Result.Success -> result.data
            }
            notifications.saveSettings(settings.copy(isEnabled = false))
        }
    }
}
