package com.prekogdevs.csuporka.mobile.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.prekogdevs.csuporka.mobile.auth.SignInRoot
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPaperBackground
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.notifications.ReminderPrompt
import org.koin.compose.koinInject

/**
 * The whole app, shared by Android and iOS. The paper reaches behind the system bars (D16), and it
 * is drawn once for the whole window, so its grid runs on unbroken below the status bar (D41).
 */
@Composable
fun App() {
    CsuporkaTheme {
        AppPaperBackground(Modifier.fillMaxSize()) {
            SessionGate(
                auth = koinInject(),
                signedOut = { SignInRoot() },
                signedIn = { ReminderPrompt { AppNavigation(navController = rememberNavController()) } },
            )
        }
    }
}
