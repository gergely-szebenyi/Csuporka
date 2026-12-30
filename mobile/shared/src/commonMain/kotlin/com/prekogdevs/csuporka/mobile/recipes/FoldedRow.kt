package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.painterResource

/** Figma "List Row" without its icon: at least 54 high, a chevron of 18 (no tokens). */
private val RowMinHeight = 54.dp
private val ChevronSize = 18.dp
private val TextGap = 1.dp

/**
 * A part of the form that a tap opens. The [subtitle] is cut to one line. The [value] stands at the
 * end, or below the [title] when both do not fit beside each other, so it can always be read.
 */
@Composable
internal fun FoldedRow(title: String, onClick: () -> Unit, subtitle: String? = null, value: String? = null) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val spacing = CsuporkaTheme.spacing
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .heightIn(min = RowMinHeight),
        horizontalArrangement = Arrangement.spacedBy(spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(vertical = spacing.space8),
            verticalArrangement = Arrangement.spacedBy(TextGap),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = EndsApart(spacing.space12),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = title, style = typography.bodyStrongSmall, color = colors.onSurface)
                if (value != null) Text(text = value, style = typography.labelChip, color = colors.onSurfaceVariant)
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = typography.bodyCaption,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            painter = painterResource(CsuporkaIcons.chev),
            contentDescription = null,
            modifier = Modifier.size(ChevronSize),
            tint = colors.onSurfaceVariant,
        )
    }
}

/** `Arrangement.SpaceBetween` with at least [spacing] between the items. */
private class EndsApart(override val spacing: Dp) : Arrangement.Horizontal {
    override fun Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        layoutDirection: LayoutDirection,
        outPositions: IntArray,
    ) = with(Arrangement.SpaceBetween) { arrange(totalSize, sizes, layoutDirection, outPositions) }
}

@Composable
private fun FoldedRowSamples() {
    Column(Modifier.width(345.dp)) {
        FoldedRow(title = "Leírás", onClick = {}, subtitle = "A lencsét előző este áztasd be, másnap főzd puhára.")
        FoldedRow(title = "Kategóriák", onClick = {}, value = "Főzelék, Hús")
        FoldedRow(title = "Kategóriák", onClick = {}, value = "Főzelék, Hús, Hal, Rizs, Krumpli, Tészta")
        FoldedRow(title = "Kategóriák", onClick = {})
    }
}

@Preview(name = "Folded rows, light")
@Composable
private fun FoldedRowsLightPreview() = CsuporkaPreview(darkTheme = false) { FoldedRowSamples() }

@Preview(name = "Folded rows, dark")
@Composable
private fun FoldedRowsDarkPreview() = CsuporkaPreview(darkTheme = true) { FoldedRowSamples() }
