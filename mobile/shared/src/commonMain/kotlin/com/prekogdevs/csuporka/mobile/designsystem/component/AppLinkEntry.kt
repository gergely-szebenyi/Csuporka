package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.math.PI
import kotlin.math.sin
import org.jetbrains.compose.resources.painterResource

/** Figma "Link Entry": a 22 clip, a 15 link icon 5 from the link (no tokens). */
private val ClipSize = 22.dp
private val LinkIconSize = 15.dp
private val LinkGap = 5.dp

/**
 * The link's wavy underline: Figma's wavy text decoration, 1.5 thick, in honey. Figma clips its
 * lower half at the text box; here the whole wave is drawn, 5 points long and 2.5 high, just
 * below the baseline.
 */
private val WaveThickness = 1.5.dp
private val WaveLength = 5.dp
private val WaveHeight = 2.5.dp
private val WaveBelowBaseline = 2.75.dp

/**
 * A recipe on the shopping list that has no ingredients, only a link (Figma "Link Entry"): the
 * clip in the margin, the [description], if any, and the [url] with the link icon and a wavy underline.
 * The whole entry is one button, at least 48 high (D36). It takes the full width and keeps the
 * Figma margins itself (78 at the start, 16 at the end).
 */
@Composable
internal fun AppLinkEntry(
    description: String?,
    url: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = ripple(), onClick = onClick)
            .heightIn(min = CsuporkaTheme.layout.touchTarget)
            .padding(
                start = CsuporkaTheme.layout.contentInset,
                end = spacing.space16,
                top = spacing.space6,
                bottom = spacing.space4,
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing.space10),
    ) {
        Icon(
            painter = painterResource(CsuporkaIcons.clip),
            contentDescription = null,
            tint = colors.onSurfaceFaint,
            modifier = Modifier.size(ClipSize),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
            if (description != null) {
                Text(text = description, style = CsuporkaTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LinkGap), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(CsuporkaIcons.link),
                    contentDescription = null,
                    tint = colors.honeyText,
                    modifier = Modifier.size(LinkIconSize),
                )
                WavyLink(url)
            }
        }
    }
}

@Composable
private fun WavyLink(url: String) {
    val honey = CsuporkaTheme.colors.honey
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = url,
        modifier = Modifier.drawBehind { layout?.let { drawWave(it, honey) } },
        style = CsuporkaTheme.typography.labelChipLink.copy(textDecoration = TextDecoration.None),
        color = CsuporkaTheme.colors.honeyText,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        onTextLayout = { layout = it },
    )
}

private fun DrawScope.drawWave(text: TextLayoutResult, color: Color) {
    val length = WaveLength.toPx()
    val half = WaveHeight.toPx() / 2
    val middle = text.firstBaseline + WaveBelowBaseline.toPx()
    val end = text.getLineRight(0)
    val wave = Path().apply {
        moveTo(0f, middle)
        var x = 0f
        while (x < end) {
            x = minOf(x + length / 8, end)
            lineTo(x, middle - half * sin(2 * PI.toFloat() * x / length))
        }
    }
    drawPath(wave, color, style = Stroke(width = WaveThickness.toPx(), cap = StrokeCap.Round))
}

@Composable
private fun LinkEntrySamples() {
    Column(Modifier.width(393.dp)) {
        AppLinkEntry(
            description = "Nincs hozzávalólista. Anya receptje, pankómorzsával.",
            url = "streetkitchen.hu/rantott-hal",
            onClick = {},
        )
    }
}

@Preview(name = "Link Entry, light")
@Composable
private fun LinkEntryLightPreview() {
    CsuporkaPreview(darkTheme = false) { LinkEntrySamples() }
}

@Preview(name = "Link Entry, dark")
@Composable
private fun LinkEntryDarkPreview() {
    CsuporkaPreview(darkTheme = true) { LinkEntrySamples() }
}
