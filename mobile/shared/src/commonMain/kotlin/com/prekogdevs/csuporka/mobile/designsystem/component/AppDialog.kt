package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow

/** The widest the dialog gets (Figma "Dialog": "max 345 wide inside a 24px-padded scrim"). */
private val DialogMaxWidth = 345.dp

/**
 * Turns off the platform's own dim behind a dialog and lets the dialog fill the window, so
 * [AppDialog] can draw the Figma scrim color, which the Android window dim cannot (D24).
 */
internal expect fun dialogPropertiesWithoutScrim(): DialogProperties

/**
 * The confirmation dialog (Figma "Dialog"): a [title], a [body], a text cancel button and a
 * danger confirm button. A tap outside and the Android back button count as cancel (D24).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicAlertDialog(
        onDismissRequest = onCancel,
        modifier = Modifier.fillMaxSize(),
        properties = dialogPropertiesWithoutScrim(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CsuporkaTheme.colors.scrim)
                .pointerInput(onCancel) { detectTapGestures { onCancel() } }
                .padding(CsuporkaTheme.spacing.space24),
            contentAlignment = Alignment.Center,
        ) {
            DialogCard(
                title = title,
                body = body,
                confirmLabel = confirmLabel,
                cancelLabel = cancelLabel,
                onConfirm = onConfirm,
                onCancel = onCancel,
                modifier = modifier,
            )
        }
    }
}

/** The dialog itself, without the window and the scrim. */
@Composable
private fun DialogCard(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val shape = RoundedCornerShape(
        topStart = radius.xl,
        topEnd = radius.xl2,
        bottomEnd = radius.xl,
        bottomStart = radius.xl,
    )
    Column(
        modifier = modifier
            .widthIn(max = DialogMaxWidth)
            .fillMaxWidth()
            .csuporkaShadow(CsuporkaTheme.shadows.dialog, shape)
            .background(colors.background, shape)
            // Taps on the card must not reach the scrim, which would cancel.
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(
                start = spacing.space22,
                top = spacing.space24,
                end = spacing.space22,
                bottom = spacing.space18,
            ),
    ) {
        Text(text = title, style = CsuporkaTheme.typography.displayDialog, color = colors.onSurface)
        Text(
            text = body,
            modifier = Modifier.padding(top = spacing.space8),
            style = CsuporkaTheme.typography.bodyRegular,
            color = colors.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = spacing.space20),
            horizontalArrangement = Arrangement.spacedBy(spacing.space10, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppButton(text = cancelLabel, onClick = onCancel, variant = ButtonVariant.Text)
            AppButton(
                text = confirmLabel,
                onClick = onConfirm,
                variant = ButtonVariant.Danger,
                size = ButtonSize.Small,
            )
        }
    }
}

@Composable
private fun DialogSample() {
    DialogCard(
        title = "Törlöd a receptet?",
        body = "A Lencsefőzelék fasírttal végleg kikerül a háztartás receptjei közül.",
        confirmLabel = "Törlés",
        cancelLabel = "Mégse",
        onConfirm = {},
        onCancel = {},
    )
}

@Preview(name = "Dialog, light")
@Composable
private fun DialogLightPreview() {
    CsuporkaPreview(darkTheme = false) { DialogSample() }
}

@Preview(name = "Dialog, dark")
@Composable
private fun DialogDarkPreview() {
    CsuporkaPreview(darkTheme = true) { DialogSample() }
}
