package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import org.koin.core.module.Module

/** Whether the phone lets the app show notifications. */
internal enum class NotificationPermission {
    /** The phone has not told yet. */
    UNKNOWN,

    /** The system can still ask the user. */
    CAN_ASK,
    ALLOWED,

    /** Only the phone's settings can allow them. */
    BLOCKED,
}

@Stable
internal interface NotificationAccess {

    /** It follows what the user changes in the phone's settings. */
    val permission: NotificationPermission

    /** Whether the user has answered the explanation of the reminder on this device. */
    val isExplained: Boolean

    fun markExplained()

    /** Opens the system's question and gives the permission after it to [onAnswer]. */
    fun ask(onAnswer: (NotificationPermission) -> Unit)

    /** Opens the phone's settings of this app's notifications. */
    fun openSettings()
}

/** Gives a screen its [NotificationAccess]. Tests put their own in its place. */
internal fun interface NotificationAccessSource {
    @Composable
    fun remember(): NotificationAccess
}

/** Provides the platform's [NotificationAccessSource]. */
internal expect val notificationAccessModule: Module
