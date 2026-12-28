package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaColors
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The Figma Note tones: Honey is information, Rust a warning, Sage a checked box. */
internal enum class NoteTone { Honey, Rust, Sage }

/** Figma "Note": the icon is 18, 9 from the text, with 13 by 11 padding (no tokens). */
private val NoteIconSize = 18.dp
private val NoteGap = 9.dp
private val NoteHorizontalPadding = 13.dp
private val NoteVerticalPadding = 11.dp

/**
 * An inline note (Figma "Note"): an icon and the wrapping [text] on the [tone]'s background.
 * It takes the width it is given; Figma puts it in a container with the 78/16 insets.
 */
@Composable
internal fun AppNote(
    text: String,
    modifier: Modifier = Modifier,
    tone: NoteTone = NoteTone.Honey,
) {
    val radius = CsuporkaTheme.radius
    val look = noteLook(tone, CsuporkaTheme.colors)
    val shape = RoundedCornerShape(
        topStart = radius.md,
        topEnd = radius.lg,
        bottomEnd = radius.md,
        bottomStart = radius.lgAlt,
    )
    Row(
        modifier = modifier
            .background(look.container, shape)
            .padding(horizontal = NoteHorizontalPadding, vertical = NoteVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(NoteGap),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(look.icon),
            contentDescription = null,
            tint = look.content,
            modifier = Modifier.size(NoteIconSize),
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = CsuporkaTheme.typography.labelDefault,
            color = look.content,
        )
    }
}

private class NoteLook(val container: Color, val content: Color, val icon: DrawableResource)

private fun noteLook(tone: NoteTone, colors: CsuporkaColors): NoteLook = when (tone) {
    NoteTone.Honey -> NoteLook(colors.honeyContainer, colors.honeyText, CsuporkaIcons.info)
    NoteTone.Rust -> NoteLook(colors.rustContainer, colors.rust, CsuporkaIcons.warn)
    NoteTone.Sage -> NoteLook(colors.sageContainer, colors.sage, CsuporkaIcons.BoxMark.checked)
}

@Composable
private fun NoteSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        NoteTone.entries.forEach { tone ->
            AppNote(text = "Csütörtökre már van recept.", tone = tone)
        }
        AppNote(
            text = "Ez a recept már szerepelt a héten, ezért a hét második felében egy másikat ajánlunk helyette.",
            tone = NoteTone.Rust,
        )
    }
}

@Preview(name = "Note, light", widthDp = 331)
@Composable
private fun NoteLightPreview() {
    CsuporkaPreview(darkTheme = false) { NoteSamples() }
}

@Preview(name = "Note, dark", widthDp = 331)
@Composable
private fun NoteDarkPreview() {
    CsuporkaPreview(darkTheme = true) { NoteSamples() }
}
