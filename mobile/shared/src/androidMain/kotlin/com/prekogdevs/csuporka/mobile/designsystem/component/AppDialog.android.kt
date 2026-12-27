package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.ui.window.DialogProperties

/** A full-window dialog with no window dim: [AppDialog] draws its own scrim. */
internal actual fun dialogPropertiesWithoutScrim(): DialogProperties = DialogProperties(
    usePlatformDefaultWidth = false,
    decorFitsSystemWindows = false,
    scrimAlpha = 0f,
)
