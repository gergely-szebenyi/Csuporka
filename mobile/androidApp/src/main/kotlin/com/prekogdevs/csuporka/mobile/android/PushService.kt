package com.prekogdevs.csuporka.mobile.android

import com.google.firebase.messaging.FirebaseMessagingService
import com.prekogdevs.csuporka.mobile.notifications.PushMessages
import org.koin.android.ext.android.inject

/**
 * Hears from Firebase under which ID this device is registered. The system itself shows a message that
 * arrives in the background, and one that arrives while the app is open is not shown.
 */
class PushService : FirebaseMessagingService() {

    private val push: PushMessages by inject()

    override fun onRegistered(installationId: String) = push.onRegistered(installationId)
}
