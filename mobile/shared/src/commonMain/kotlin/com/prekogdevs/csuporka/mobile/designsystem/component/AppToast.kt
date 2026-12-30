package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow

/** Figma "Toast": "Place absolutely 16px from the screen sides, 100px above the bottom." */
private val ToastBottomOffset = 100.dp

/** The text's vertical padding in Figma "Toast" (13, no token). */
private val ToastTextVerticalPadding = 13.dp

/**
 * Shows the toasts of [hostState] at the Figma place: 16 from the screen sides and 100 above the
 * bottom of what it is given, so put it at the bottom of the full screen. A screen above the Bottom
 * Nav, which is 88 of those 100 high, passes a smaller [bottomOffset]. The caller chooses how long
 * a toast stays (D23).
 */
@Composable
internal fun AppToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomOffset: Dp = ToastBottomOffset,
) {
    val edge = CsuporkaTheme.spacing.space16
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(start = edge, end = edge, bottom = bottomOffset),
    ) { data ->
        AppToast(
            text = data.visuals.message,
            actionLabel = data.visuals.actionLabel,
            onActionClick = data::performAction,
        )
    }
}

/**
 * One toast (Figma "Toast"): the wrapping [text] and the optional [actionLabel] on the right.
 * The action is at least 48 high, the touch target (decided by the user), so a one-line toast
 * with an action is 48 high instead of Figma's 43.
 */
@Composable
internal fun AppToast(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: () -> Unit = {},
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val style = CsuporkaTheme.typography.labelChip
    val shape = RoundedCornerShape(
        topStart = radius.md,
        topEnd = radius.lg,
        bottomEnd = radius.md,
        bottomStart = radius.lgAlt,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .csuporkaShadow(CsuporkaTheme.shadows.toast, shape)
            .background(colors.inverseSurface, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = spacing.space16),
        horizontalArrangement = Arrangement.spacedBy(spacing.space10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f).padding(vertical = ToastTextVerticalPadding),
            style = style,
            color = colors.inverseOnSurface,
        )
        if (actionLabel != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = CsuporkaTheme.layout.touchTarget)
                    .clickable(role = Role.Button, onClick = onActionClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = actionLabel, style = style, color = colors.inversePrimary)
            }
        }
    }
}

@Composable
private fun ToastSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space16)) {
        AppToast(text = "Paprikás csirke nokedlivel törölve keddről", actionLabel = "Visszavonás")
        AppToast(text = "Paprikás csirke nokedlivel törölve keddről")
    }
}

@Preview(name = "Toast, light", widthDp = 393)
@Composable
private fun ToastLightPreview() {
    CsuporkaPreview(darkTheme = false) { ToastSamples() }
}

@Preview(name = "Toast, dark", widthDp = 393)
@Composable
private fun ToastDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ToastSamples() }
}
