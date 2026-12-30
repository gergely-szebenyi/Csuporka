package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** Sizes Figma draws without a variable: the track, the knob and its inset, the disabled opacity. */
private val TrackWidth = 52.dp
private val TrackHeight = 30.dp
private val KnobSize = 21.dp
private val KnobInset = 4.6.dp
internal const val DisabledAlpha = 0.4f

/**
 * The 52 by 30 switch with the ink outline (Figma "Toggle"). On has the honey track with the knob
 * on the right, off has the paper track with the knob on the left. A disabled toggle is drawn at
 * 40 % opacity and does not change.
 *
 * It is drawn by hand, not with the Material 3 `Switch`, whose fixed 52 by 32 track and changing
 * knob size cannot match Figma. Screen readers announce it as a switch with its state, and its
 * touch area is 48 points tall. The knob moves without animation.
 */
@Composable
internal fun AppToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = null,
                indication = ripple(bounded = false),
                onValueChange = onCheckedChange,
            )
            .alpha(if (enabled) 1f else DisabledAlpha),
    ) {
        ToggleTrack(checked)
    }
}

/**
 * The toggle's look alone, with no touch handling or semantics, for a row that switches as a whole
 * and carries the switch's semantics itself (List Row, D34).
 */
@Composable
internal fun ToggleTrack(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    Box(
        modifier = modifier
            .size(TrackWidth, TrackHeight)
            .background(if (checked) colors.honey else colors.background, CircleShape)
            .border(CsuporkaTheme.strokes.default, colors.onSurface, CircleShape),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .padding(horizontal = KnobInset)
                .size(KnobSize)
                .background(if (checked) colors.onHoney else colors.onSurface, CircleShape),
        )
    }
}

@Composable
private fun ToggleSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        AppToggle(checked = true, onCheckedChange = {})
        AppToggle(checked = false, onCheckedChange = {})
        AppToggle(checked = false, onCheckedChange = {}, enabled = false)
        AppToggle(checked = true, onCheckedChange = {}, enabled = false)
    }
}

@Preview(name = "Toggle, light")
@Composable
private fun ToggleLightPreview() {
    CsuporkaPreview(darkTheme = false) { ToggleSamples() }
}

@Preview(name = "Toggle, dark")
@Composable
private fun ToggleDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ToggleSamples() }
}
