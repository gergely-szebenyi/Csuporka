package com.prekogdevs.csuporka.mobile.notifications

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result

/**
 * Stands in for the backend: it keeps the settings until the app ends, and no device gets a
 * reminder. `app-notifications-connect` replaces it with the real repository and deletes it.
 */
internal class InMemoryNotificationRepository : NotificationRepository {

    private var settings = NotificationSettings()

    override suspend fun getSettings(): Result<NotificationSettings, DataError> = Result.Success(settings)

    override suspend fun saveSettings(settings: NotificationSettings): EmptyResult<DataError> {
        this.settings = settings
        return Result.Success(Unit)
    }

    override suspend fun registerDevice(installationId: String): EmptyResult<DataError> = Result.Success(Unit)
}
