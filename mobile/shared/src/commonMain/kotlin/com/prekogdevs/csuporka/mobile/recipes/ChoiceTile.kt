package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Category Option": 93 by 44, the icon 20 (no tokens). */
private val TileMinWidth = 93.dp
private val TileMinHeight = 44.dp
private val TileIconSize = 20.dp

/** The corners of the design's small fields and tiles: 10/13/10/12. */
internal val fieldShape: RoundedCornerShape
    @Composable @ReadOnlyComposable get() = with(CsuporkaTheme.radius) {
        RoundedCornerShape(topStart = sm, topEnd = mdAlt, bottomEnd = sm, bottomStart = md)
    }

/** A recipe category to choose in the form (Figma "Category Option"); a second tap clears it. */
@Composable
internal fun CategoryTile(category: Category, isChosen: Boolean, onToggle: () -> Unit) {
    ChoiceTile(
        label = stringResource(category.label),
        icon = category.icon,
        isChosen = isChosen,
        interaction = Modifier.toggleable(value = isChosen, role = Role.Checkbox, onValueChange = { onToggle() }),
    )
}

/** One of several choices, in the look of the Category Option without its icon. */
@Composable
internal fun OptionTile(label: String, isChosen: Boolean, onClick: () -> Unit) {
    ChoiceTile(
        label = label,
        icon = null,
        isChosen = isChosen,
        interaction = Modifier.selectable(selected = isChosen, role = Role.RadioButton, onClick = onClick),
    )
}

/** Grows with its label, because the system text can be large. */
@Composable
private fun ChoiceTile(label: String, icon: DrawableResource?, isChosen: Boolean, interaction: Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val shape = fieldShape
    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (isChosen) colors.honeyContainer else colors.textFieldContainer)
            .border(CsuporkaTheme.strokes.default, if (isChosen) colors.onSurface else colors.outline, shape)
            .then(interaction)
            .widthIn(min = TileMinWidth)
            .heightIn(min = TileMinHeight)
            // Figma's "Krumpli" reaches the tile's end padding, so the end has less of it.
            .padding(start = spacing.space10, end = spacing.space2),
        horizontalArrangement = Arrangement.spacedBy(spacing.space6),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val content = if (isChosen) colors.onSurface else colors.onSurfaceVariant
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(TileIconSize), tint = content)
        }
        Text(text = label, style = CsuporkaTheme.typography.labelChip, color = content)
    }
}

/** The tiles in rows, three beside each other on a phone. */
@Composable
internal fun TileGrid(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val gap = Arrangement.spacedBy(CsuporkaTheme.spacing.space8)
    FlowRow(modifier = modifier, horizontalArrangement = gap, verticalArrangement = gap) { content() }
}

@Composable
private fun TileSamples() {
    TileGrid(Modifier.widthIn(max = 295.dp)) {
        Category.entries.forEach { CategoryTile(it, isChosen = it == Category.MEAT, onToggle = {}) }
        OptionTile("dkg", isChosen = false, onClick = {})
        OptionTile("db", isChosen = true, onClick = {})
    }
}

@Preview(name = "Tiles, light")
@Composable
private fun TilesLightPreview() = CsuporkaPreview(darkTheme = false) { TileSamples() }

@Preview(name = "Tiles, dark")
@Composable
private fun TilesDarkPreview() = CsuporkaPreview(darkTheme = true) { TileSamples() }
