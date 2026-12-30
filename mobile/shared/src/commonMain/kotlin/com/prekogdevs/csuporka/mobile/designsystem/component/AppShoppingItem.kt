package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** Figma "Shopping Item": 48 high (D38); the box is 20. */
private val ItemMinHeight = 48.dp
private val ItemBoxSize = 20.dp

/** The hand-drawn strike: 2 thick, 3 past the name at both ends, tilted 1.5°, 0.69 above the middle. */
private val StrikeThickness = 2.dp
private val StrikeOverhang = 3.dp
private const val StrikeTilt = -1.5f
private val StrikeLift = 0.69.dp

/**
 * A line of the shopping list (Figma "Shopping Item"): the box, the [name] and the [quantity] on a
 * line, with the page's edges beside them. A long quantity stands below the name. A checked item is
 * faint, with a rust strike through the name.
 *
 * The whole row is one checkbox that checks and unchecks the item (D28).
 */
@Composable
internal fun AppShoppingItem(
    name: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    quantity: String? = null,
) {
    val colors = CsuporkaTheme.colors
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                interactionSource = null,
                indication = ripple(),
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = CsuporkaTheme.layout.pageEdge)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .heightIn(min = ItemMinHeight)
            .padding(vertical = CsuporkaTheme.spacing.space4),
        horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppBoxMark(
            state = if (checked) BoxMarkState.Checked else BoxMarkState.Empty,
            modifier = Modifier.size(ItemBoxSize),
        )
        NameWithValue(
            gap = CsuporkaTheme.spacing.space10,
            modifier = Modifier.weight(1f),
            name = { StruckName(name, checked) },
            value = {
                if (quantity != null) {
                    Text(
                        text = quantity,
                        style = CsuporkaTheme.typography.labelDefault,
                        color = if (checked) colors.onSurfaceFaint else colors.onSurfaceVariant,
                    )
                }
            },
        )
    }
}

/** The item's name; when [struck], faint with the rust strike over every line of it. */
@Composable
private fun StruckName(name: String, struck: Boolean) {
    val colors = CsuporkaTheme.colors
    val rust = colors.rust
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = name,
        modifier = Modifier.drawWithContent {
            drawContent()
            val text = layout
            if (struck && text != null) drawStrike(text, rust)
        },
        style = CsuporkaTheme.typography.bodyItem,
        color = if (struck) colors.onSurfaceFaint else colors.onSurface,
        onTextLayout = { layout = it },
    )
}

private fun DrawScope.drawStrike(text: TextLayoutResult, color: Color) {
    val thickness = StrikeThickness.toPx()
    val overhang = StrikeOverhang.toPx()
    for (line in 0 until text.lineCount) {
        val left = text.getLineLeft(line) - overhang
        val right = text.getLineRight(line) + overhang
        val middle = (text.getLineTop(line) + text.getLineBottom(line)) / 2 - StrikeLift.toPx()
        rotate(StrikeTilt, pivot = Offset((left + right) / 2, middle)) {
            drawRoundRect(
                color = color,
                topLeft = Offset(left, middle - thickness / 2),
                size = Size(right - left, thickness),
                cornerRadius = CornerRadius(thickness / 2),
            )
        }
    }
}

/** The row's bottom line, drawn inside its bounds. */
internal fun DrawScope.drawBottomLine(color: Color, width: Dp) {
    val stroke = width.toPx()
    drawRect(color, topLeft = Offset(0f, size.height - stroke), size = Size(size.width, stroke))
}

@Composable
private fun ShoppingItemSamples() {
    Column(Modifier.width(393.dp)) {
        AppShoppingItem(name = "Lencse", quantity = "500 g", checked = false, onCheckedChange = {})
        AppShoppingItem(name = "Lencse", quantity = "500 g", checked = true, onCheckedChange = {})
        AppShoppingItem(name = "Tejföl", quantity = "400 g + 400 g", checked = false, onCheckedChange = {})
        AppShoppingItem(
            name = "Füstölt főtt tarja, vékonyra szeletelve, a hentes pultjáról",
            quantity = "30 dkg",
            checked = true,
            onCheckedChange = {},
        )
    }
}

@Preview(name = "Shopping Item, light")
@Composable
private fun ShoppingItemLightPreview() {
    CsuporkaPreview(darkTheme = false) { ShoppingItemSamples() }
}

@Preview(name = "Shopping Item, dark")
@Composable
private fun ShoppingItemDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ShoppingItemSamples() }
}
