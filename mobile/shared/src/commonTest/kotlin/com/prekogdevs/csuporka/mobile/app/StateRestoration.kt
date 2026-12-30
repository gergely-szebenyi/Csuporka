package com.prekogdevs.csuporka.mobile.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue

/** Leaves out the screen and brings it back with its saved state, as the navigation does. */
internal class StateRestoration {
    var isShown by mutableStateOf(true)

    @Composable
    fun Content(screen: @Composable () -> Unit) {
        val holder = rememberSaveableStateHolder()
        if (isShown) holder.SaveableStateProvider("screen") { screen() }
    }
}
