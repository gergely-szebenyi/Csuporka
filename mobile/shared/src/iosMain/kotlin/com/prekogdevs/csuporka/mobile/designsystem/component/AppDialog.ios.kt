package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.DialogProperties

/** A full-screen dialog with a transparent scrim: [AppDialog] draws its own scrim. */
internal actual fun dialogPropertiesWithoutScrim(): DialogProperties = DialogProperties(
    usePlatformDefaultWidth = false,
    usePlatformInsets = false,
    scrimColor = Color.Transparent,
)
