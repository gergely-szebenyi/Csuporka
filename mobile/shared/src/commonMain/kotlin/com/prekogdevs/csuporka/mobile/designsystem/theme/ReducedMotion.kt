package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * Whether the device asks for reduced motion (D19): animations turned off on Android,
 * Reduce Motion on iOS.
 */
internal expect fun isReducedMotionEnabled(): Boolean

/** The reduced-motion setting, read again whenever the app comes back to the foreground. */
@Composable
internal fun rememberReducedMotion(): Boolean {
    var reducedMotion by remember { mutableStateOf(isReducedMotionEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        reducedMotion = isReducedMotionEnabled()
    }
    return reducedMotion
}
