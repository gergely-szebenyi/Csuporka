package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_variety
import com.prekogdevs.csuporka.mobile.resources.planner_variety_covered
import com.prekogdevs.csuporka.mobile.resources.planner_variety_missing
import com.prekogdevs.csuporka.mobile.resources.planner_variety_not_planned
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Variety Item": sizes without a token. */
private val RingSize = 38.dp
private val RingStroke = 1.8.dp
private val RingDash = 4.dp
private val RingDashGap = 3.dp
private val ItemIconSize = 24.dp
private val ItemGap = 3.dp

/** With a large system text the names need more room, so the categories take two rows. */
private const val ColumnsInOneRow = 6
private const val ColumnsInTwoRows = 3

/**
 * Which categories the week covers (Figma "Variety"): their icons in a row with the names below,
 * or in two rows when a name does not fit in a sixth of the width.
 */
@Composable
internal fun VarietyBlock(variety: Map<Category, VarietyMark>, modifier: Modifier = Modifier) {
    val spacing = CsuporkaTheme.spacing
    val nameStyle = CsuporkaTheme.typography.labelSmall
    val names = variety.keys.map { stringResource(it.label) }
    val textMeasurer = rememberTextMeasurer()
    val widestName = remember(textMeasurer, names, nameStyle, LocalDensity.current) {
        names.maxOfOrNull { textMeasurer.measure(it, nameStyle, softWrap = false, maxLines = 1).size.width } ?: 0
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.space8)) {
        Text(
            text = stringResource(Res.string.planner_variety),
            modifier = Modifier.semantics { heading() },
            color = CsuporkaTheme.colors.onSurface,
            style = CsuporkaTheme.typography.displaySection,
        )
        BoxWithConstraints {
            val columns = if (widestName <= constraints.maxWidth / ColumnsInOneRow) ColumnsInOneRow else ColumnsInTwoRows
            Column(verticalArrangement = Arrangement.spacedBy(spacing.space8)) {
                variety.entries.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { (category, mark) -> VarietyItem(category, mark, Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** A category's icon and name (Figma "Variety Item"); a missing one is in a dashed ring. It cannot be tapped. */
@Composable
private fun VarietyItem(category: Category, mark: VarietyMark, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val label = stringResource(category.label)
    val state = stringResource(
        when (mark) {
            VarietyMark.COVERED -> Res.string.planner_variety_covered
            VarietyMark.MISSING -> Res.string.planner_variety_missing
            VarietyMark.NOT_PLANNED -> Res.string.planner_variety_not_planned
        },
    )
    val color = when (mark) {
        VarietyMark.COVERED -> colors.onSurface
        VarietyMark.MISSING -> colors.rust
        VarietyMark.NOT_PLANNED -> colors.onSurfaceFaint
    }
    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = label
            stateDescription = state
        },
        verticalArrangement = Arrangement.spacedBy(ItemGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(RingSize)
                .then(if (mark == VarietyMark.MISSING) Modifier.dashedRing(color) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(category.icon), contentDescription = null, Modifier.size(ItemIconSize), color)
        }
        Text(label, color = color, style = CsuporkaTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}

private fun Modifier.dashedRing(color: Color): Modifier = drawBehind {
    val stroke = RingStroke.toPx()
    drawCircle(
        color = color,
        radius = (size.minDimension - stroke) / 2,
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(RingDash.toPx(), RingDashGap.toPx()))),
    )
}

@Composable
private fun VarietyBlockSamples() {
    val oneMissing = Category.entries.associateWith {
        if (it == Category.RICE) VarietyMark.MISSING else VarietyMark.COVERED
    }
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        VarietyBlock(oneMissing, Modifier.width(345.dp))
        VarietyBlock(Category.entries.associateWith { VarietyMark.NOT_PLANNED }, Modifier.width(345.dp))
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
            VarietyBlock(oneMissing, Modifier.width(312.dp))
        }
    }
}

@Preview(name = "Variety Block, light")
@Composable
private fun VarietyBlockLightPreview() {
    CsuporkaPreview(darkTheme = false) { VarietyBlockSamples() }
}

@Preview(name = "Variety Block, dark")
@Composable
private fun VarietyBlockDarkPreview() {
    CsuporkaPreview(darkTheme = true) { VarietyBlockSamples() }
}
