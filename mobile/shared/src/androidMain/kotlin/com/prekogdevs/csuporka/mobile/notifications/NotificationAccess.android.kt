package com.prekogdevs.csuporka.mobile.notifications

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import java.io.File
import java.io.IOException
import org.koin.dsl.module

internal actual val notificationAccessModule = module {
    single {
        NotificationAccessSource {
            val context = LocalContext.current
            val activity = LocalActivity.current
            val access = remember(context, activity) { AndroidNotificationAccess(context, activity) }
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                access.onAnswer(isGranted)
            }
            access.launch = { launcher.launch(it) }
            // The user may come back from the phone's settings.
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { access.refresh() }
            access
        }
    }
}

private class AndroidNotificationAccess(
    private val context: Context,
    private val activity: Activity?,
) : NotificationAccess {

    private val explained = AndroidMark(context, "reminder-explained")

    /** Android does not tell a question that was never asked from one that was refused. */
    private val answered = AndroidMark(context, "notifications-answered")

    override var permission by mutableStateOf(readPermission())
        private set

    override var isExplained by mutableStateOf(explained.isSet)
        private set

    lateinit var launch: (permission: String) -> Unit
    private var waiting: ((NotificationPermission) -> Unit)? = null

    override fun markExplained() {
        explained.set()
        isExplained = true
    }

    override fun ask(onAnswer: (NotificationPermission) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || permission != NotificationPermission.CAN_ASK) {
            onAnswer(permission)
            return
        }
        waiting = onAnswer
        launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun onAnswer(isGranted: Boolean) {
        // Closing the question without an answer is no refusal: Android can ask again.
        val isRefused = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
        if (isGranted || isRefused) answered.set()
        refresh()
        waiting?.invoke(permission)
        waiting = null
    }

    fun refresh() {
        permission = readPermission()
    }

    private fun readPermission(): NotificationPermission = when {
        NotificationManagerCompat.from(context).areNotificationsEnabled() -> NotificationPermission.ALLOWED
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || answered.isSet -> NotificationPermission.BLOCKED
        else -> NotificationPermission.CAN_ASK
    }

    override fun openSettings() {
        val settings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        try {
            context.startActivity(settings)
        } catch (_: ActivityNotFoundException) {
            // A phone without this settings screen: there is nothing else to open.
        }
    }
}

/** Something that happened once on this device. It is not backed up, so a new phone starts without it. */
private class AndroidMark(context: Context, name: String) {

    private val file = File(context.noBackupFilesDir, name)

    val isSet: Boolean get() = file.exists()

    fun set() {
        try {
            file.createNewFile()
        } catch (_: IOException) {
            // A full phone: the app asks again at the next start.
        }
    }
}
