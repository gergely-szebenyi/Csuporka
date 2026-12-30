package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBoxMark
import com.prekogdevs.csuporka.mobile.designsystem.component.BoxMarkState
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalSizeVariant
import com.prekogdevs.csuporka.mobile.designsystem.theme.SizeVariant
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_variety
import com.prekogdevs.csuporka.mobile.resources.planner_variety_covered
import com.prekogdevs.csuporka.mobile.resources.planner_variety_missing
import com.prekogdevs.csuporka.mobile.resources.planner_variety_not_planned
import org.jetbrains.compose.resources.stringResource

/** Figma "Variety Block" and "Variety Chip": sizes without a token. */
private const val ChipsInRow = 3
private val ChipRowGap = 7.dp
private val ChipMarkSize = 21.dp
private val CompactChipGap = 5.dp

/**
 * Which categories the week covers (Figma "Variety Block"), three in a row. With a large system
 * text fewer fit, and the rest continue in the next row.
 */
@Composable
internal fun VarietyBlock(variety: Map<Category, VarietyMark>, modifier: Modifier = Modifier) {
    val spacing = CsuporkaTheme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.space8)) {
        Text(
            text = stringResource(Res.string.planner_variety),
            modifier = Modifier.semantics { heading() },
            color = CsuporkaTheme.colors.onSurface,
            style = CsuporkaTheme.typography.displaySection,
        )
        BoxWithConstraints {
            // In whole pixels, so that three chips never miss the row by rounding.
            val chipWidth = with(LocalDensity.current) {
                ((constraints.maxWidth - spacing.space6.roundToPx() * (ChipsInRow - 1)) / ChipsInRow).toDp()
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.space6),
                verticalArrangement = Arrangement.spacedBy(ChipRowGap),
                maxItemsInEachRow = ChipsInRow,
            ) {
                variety.forEach { (category, mark) ->
                    VarietyChip(category, mark, Modifier.widthIn(min = chipWidth))
                }
            }
        }
    }
}

/** A category and its mark (Figma "Variety Chip"). It cannot be tapped. */
@Composable
internal fun VarietyChip(category: Category, mark: VarietyMark, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val isCompact = CsuporkaTheme.sizeVariant == SizeVariant.Small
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
    Row(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = label
            stateDescription = state
        },
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) CompactChipGap else CsuporkaTheme.spacing.space6),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppBoxMark(
            state = when (mark) {
                VarietyMark.COVERED -> BoxMarkState.Checked
                VarietyMark.MISSING -> BoxMarkState.Missing
                VarietyMark.NOT_PLANNED -> BoxMarkState.Empty
            },
            modifier = Modifier.size(ChipMarkSize),
            color = color,
        )
        Text(label, color = color, style = if (isCompact) typography.labelSmall else typography.labelChip)
    }
}

@Composable
private fun VarietyBlockSamples() {
    val oneMissing = Category.entries.associateWith {
        if (it == Category.RICE) VarietyMark.MISSING else VarietyMark.COVERED
    }
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        VarietyBlock(oneMissing, Modifier.width(295.dp))
        VarietyBlock(Category.entries.associateWith { VarietyMark.NOT_PLANNED }, Modifier.width(295.dp))
        CompositionLocalProvider(LocalSizeVariant provides SizeVariant.Small) {
            VarietyBlock(oneMissing, Modifier.width(262.dp))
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
