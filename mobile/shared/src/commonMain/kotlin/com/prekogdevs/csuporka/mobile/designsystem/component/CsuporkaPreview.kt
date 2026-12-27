package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/**
 * Wraps a component's `@Preview` in [CsuporkaTheme] on the paper color, so every preview shows
 * the component as it looks in the app, in light or dark (D6).
 */
@Composable
internal fun CsuporkaPreview(darkTheme: Boolean, content: @Composable () -> Unit) {
    CsuporkaTheme(darkTheme = darkTheme) {
        Box(Modifier.background(CsuporkaTheme.colors.background).padding(CsuporkaTheme.spacing.space16)) {
            content()
        }
    }
}
