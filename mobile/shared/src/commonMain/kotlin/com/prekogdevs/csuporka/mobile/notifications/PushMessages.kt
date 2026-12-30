package com.prekogdevs.csuporka.mobile.notifications

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * What Firebase and the system tell the app about push messages. The Android app and the iOS app
 * call it; without the Firebase files there is no
 * [installationId].
 */
class PushMessages {

    private val _installationId = MutableStateFlow<String?>(null)

    /** The address of this app on this device at Firebase; `null` until it is registered there. */
    internal val installationId: StateFlow<String?> = _installationId.asStateFlow()

    private val _taps = Channel<Unit>(Channel.CONFLATED)

    /** A tap on a reminder waits here until somebody collects it, for example during the sign-in. */
    internal val taps: Flow<Unit> = _taps.receiveAsFlow()

    /** Firebase registered this device under [installationId], for the first time, again or anew. */
    fun onRegistered(installationId: String) {
        _installationId.value = installationId
    }

    /** The user tapped on a reminder. */
    fun onTap() {
        _taps.trySend(Unit)
    }
}
