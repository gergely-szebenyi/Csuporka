package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.IconButton as MaterialIconButton

/** The icon inside an Icon Button (Figma: "one 24px icon"). */
private val IconSize = 24.dp

/**
 * A round 44-point button holding one 24-point [icon] in ink (Figma "Icon Button"). It takes a
 * 48-point slot, so its touch area is 48 by 48 around the drawn button. Screen readers announce
 * [contentDescription] as a button; the calling feature gives it (D18).
 */
@Composable
internal fun IconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MaterialIconButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(CsuporkaTheme.layout.iconButton),
        colors = IconButtonDefaults.iconButtonColors(contentColor = CsuporkaTheme.colors.onSurface),
        shape = CircleShape,
    ) {
        Icon(painter = painterResource(icon), contentDescription = contentDescription, modifier = Modifier.size(IconSize))
    }
}

@Composable
private fun IconButtonSamples() {
    Row {
        IconButton(icon = CsuporkaIcons.pen, contentDescription = "Szerkesztés", onClick = {})
        IconButton(icon = CsuporkaIcons.trash, contentDescription = "Törlés", onClick = {})
    }
}

@Preview(name = "Icon Button, light")
@Composable
private fun IconButtonLightPreview() {
    CsuporkaPreview(darkTheme = false) { IconButtonSamples() }
}

@Preview(name = "Icon Button, dark")
@Composable
private fun IconButtonDarkPreview() {
    CsuporkaPreview(darkTheme = true) { IconButtonSamples() }
}
