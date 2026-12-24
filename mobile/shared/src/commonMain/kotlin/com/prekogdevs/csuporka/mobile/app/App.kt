package com.prekogdevs.csuporka.mobile.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController

/** The whole app, shared by Android and iOS. */
@Composable
fun App() {
    MaterialTheme {
        AppNavigation(navController = rememberNavController())
    }
}
