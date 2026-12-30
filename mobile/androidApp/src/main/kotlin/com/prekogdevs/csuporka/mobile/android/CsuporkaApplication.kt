package com.prekogdevs.csuporka.mobile.android

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.prekogdevs.csuporka.mobile.app.initKoin
import org.koin.android.ext.koin.androidContext

class CsuporkaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@CsuporkaApplication)
        }
        createReminderChannel()
        registerForPush()
    }

    private fun createReminderChannel() {
        val channel = NotificationChannel(
            getString(R.string.reminder_channel_id),
            getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** [PushService] gets the answer. Firebase also registers by itself, but not at every start. */
    private fun registerForPush() {
        // A build without google-services.json has no Firebase.
        if (FirebaseApp.getApps(this).isNotEmpty()) FirebaseMessaging.getInstance().register()
    }
}
