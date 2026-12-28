package com.prekogdevs.csuporka.mobile.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** The whole app, shared by Android and iOS. */
@Composable
fun App() {
    CsuporkaTheme {
        AppNavigation(navController = rememberNavController())
    }
}
