package com.prekogdevs.csuporka.mobile.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prekogdevs.csuporka.mobile.auth.AuthRepository
import com.prekogdevs.csuporka.mobile.auth.SessionState

/**
 * Shows [signedIn] during a session and [signedOut] without one; while the session is being
 * restored it shows nothing.
 *
 * Nothing of [signedIn] outlives the session: its ViewModels are cleared, and its saved state is not
 * given to the next session. Turning the phone keeps both.
 */
@Composable
internal fun SessionGate(auth: AuthRepository, signedOut: @Composable () -> Unit, signedIn: @Composable () -> Unit) {
    val session by auth.session.collectAsStateWithLifecycle()
    val viewModels = viewModel { SessionViewModels() }
    // Counts the sign-outs, so that saved state from before one is under another key.
    var generation by rememberSaveable { mutableIntStateOf(0) }
    when (session) {
        SessionState.RESTORING -> Unit
        SessionState.SIGNED_OUT -> {
            LaunchedEffect(Unit) { generation++ }
            signedOut()
        }
        SessionState.SIGNED_IN -> key(generation) {
            // Before the content, so that it is disposed after it.
            DisposableEffect(viewModels) {
                onDispose { if (auth.session.value != SessionState.SIGNED_IN) viewModels.viewModelStore.clear() }
            }
            CompositionLocalProvider(LocalViewModelStoreOwner provides viewModels, content = signedIn)
        }
    }
}

/** Holds the ViewModels of the signed-in part. It is a ViewModel itself, to survive a rotation. */
private class SessionViewModels : ViewModel(), ViewModelStoreOwner {

    override val viewModelStore = ViewModelStore()

    override fun onCleared() = viewModelStore.clear()
}
