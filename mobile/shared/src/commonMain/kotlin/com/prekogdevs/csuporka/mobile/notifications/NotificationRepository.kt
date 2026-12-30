package com.prekogdevs.csuporka.mobile.notifications

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.datetime.LocalTime

/** The user's daily reminder of empty days. */
internal data class NotificationSettings(
    val isEnabled: Boolean = true,
    val time: LocalTime = LocalTime(hour = 10, minute = 0),
)

/** The user's reminder and the devices that get it. No function throws; every failure is a [DataError]. */
internal interface NotificationRepository {

    suspend fun getSettings(): Result<NotificationSettings, DataError>

    suspend fun saveSettings(settings: NotificationSettings): EmptyResult<DataError>

    /** Tells the backend that this device, which Firebase knows by [installationId], belongs to the user. */
    suspend fun registerDevice(installationId: String): EmptyResult<DataError>
}
