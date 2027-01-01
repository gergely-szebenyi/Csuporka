package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.CompletableDeferred
import org.koin.dsl.module

/** Keeps what it is given, unless [saveAnswer] is a failure. While [hold] is set, each call waits for it. */
internal class FakeNotificationRepository : NotificationRepository {

    var settings: Result<NotificationSettings, DataError> = Result.Success(NotificationSettings())
    var saveAnswer: EmptyResult<DataError> = Result.Success(Unit)
    var hold: CompletableDeferred<Unit>? = null
    val saves = mutableListOf<NotificationSettings>()
    val devices = mutableListOf<String>()

    override suspend fun getSettings(): Result<NotificationSettings, DataError> {
        val answer = settings
        hold?.await()
        return answer
    }

    override suspend fun saveSettings(settings: NotificationSettings): EmptyResult<DataError> {
        saves += settings
        val answer = saveAnswer
        hold?.await()
        if (answer is Result.Success) this.settings = Result.Success(settings)
        return answer
    }

    override suspend fun registerDevice(installationId: String): EmptyResult<DataError> {
        devices += installationId
        return Result.Success(Unit)
    }
}

/** A phone on which the user gives [answer] to the system's question. */
internal class FakeNotificationAccess(
    permission: NotificationPermission = NotificationPermission.ALLOWED,
    var answer: NotificationPermission = NotificationPermission.ALLOWED,
) : NotificationAccess {

    override var permission by mutableStateOf(permission)
    override var isExplained by mutableStateOf(false)
        private set
    var asked = 0
        private set
    var openedSettings = 0
        private set

    override fun markExplained() {
        isExplained = true
    }

    override fun ask(onAnswer: (NotificationPermission) -> Unit) {
        asked++
        permission = answer
        onAnswer(answer)
    }

    override fun openSettings() {
        openedSettings++
    }
}

/** Puts [access] in the place of the phone's own; by default nothing has to be asked. */
internal fun notificationAccess(access: NotificationAccess = FakeNotificationAccess()) =
    module { single { NotificationAccessSource { access } } }
