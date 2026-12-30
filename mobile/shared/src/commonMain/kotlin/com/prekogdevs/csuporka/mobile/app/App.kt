package com.prekogdevs.csuporka.mobile.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.prekogdevs.csuporka.mobile.auth.SignInRoot
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.notifications.ReminderPrompt
import org.koin.compose.koinInject

/**
 * The whole app, shared by Android and iOS. The background is drawn once for the whole window and
 * reaches behind the system bars (D16).
 */
@Composable
fun App() {
    CsuporkaTheme {
        Box(Modifier.fillMaxSize().background(CsuporkaTheme.colors.background)) {
            SessionGate(
                auth = koinInject(),
                signedOut = { SignInRoot() },
                signedIn = { ReminderPrompt { AppNavigation(navController = rememberNavController()) } },
            )
        }
    }
}
