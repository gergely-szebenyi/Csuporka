package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/** The app's [PushMessages], for the Swift code that Firebase and the system call. */
fun pushMessages(): PushMessages = KoinPlatform.getKoin().get()

internal actual val notificationAccessModule = module {
    single {
        NotificationAccessSource {
            val access = remember { IosNotificationAccess() }
            // Also when the user comes back from the phone's settings.
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { access.refresh() }
            access
        }
    }
}

private const val EXPLAINED_KEY = "reminderExplained"

private class IosNotificationAccess : NotificationAccess {

    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override var permission by mutableStateOf(NotificationPermission.UNKNOWN)
        private set

    override var isExplained by mutableStateOf(NSUserDefaults.standardUserDefaults.boolForKey(EXPLAINED_KEY))
        private set

    override fun markExplained() {
        NSUserDefaults.standardUserDefaults.setBool(true, forKey = EXPLAINED_KEY)
        isExplained = true
    }

    override fun ask(onAnswer: (NotificationPermission) -> Unit) {
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, _ ->
            refresh(onAnswer)
        }
    }

    fun refresh(onRead: (NotificationPermission) -> Unit = {}) {
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val read = when (settings?.authorizationStatus) {
                UNAuthorizationStatusNotDetermined -> NotificationPermission.CAN_ASK
                UNAuthorizationStatusDenied -> NotificationPermission.BLOCKED
                else -> NotificationPermission.ALLOWED
            }
            // iOS answers on a thread of its own.
            dispatch_async(dispatch_get_main_queue()) {
                permission = read
                onRead(read)
            }
        }
    }

    override fun openSettings() {
        val settings = NSURL.URLWithString(UIApplicationOpenNotificationSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(settings, options = emptyMap<Any?, Any>(), completionHandler = null)
    }
}
