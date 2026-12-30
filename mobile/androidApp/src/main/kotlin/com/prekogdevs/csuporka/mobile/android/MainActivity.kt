package com.prekogdevs.csuporka.mobile.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.prekogdevs.csuporka.mobile.app.App
import com.prekogdevs.csuporka.mobile.notifications.PushMessages
import org.koin.android.ext.android.inject

/** Firebase puts this into the intent of a tap on one of its messages. */
private const val PUSH_MESSAGE_ID = "google.message_id"

class MainActivity : ComponentActivity() {

    private val push: PushMessages by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // A recreated activity gets the same intent again.
        if (savedInstanceState == null) reportTap(intent)
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reportTap(intent)
    }

    private fun reportTap(intent: Intent) {
        if (intent.hasExtra(PUSH_MESSAGE_ID)) push.onTap()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
