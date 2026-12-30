package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * A [name] at the start and a [value] at the end of the full width, [gap] apart. The name wraps
 * between its words; when not even its longest word fits beside the value, the value stands below it.
 */
@Composable
internal fun NameWithValue(
    gap: Dp,
    modifier: Modifier = Modifier,
    name: @Composable () -> Unit,
    value: @Composable () -> Unit,
) {
    Layout(contents = listOf(name, value), modifier = modifier) { (names, values), constraints ->
        val width = constraints.maxWidth
        val nameText = names.single()
        val valueText = values.singleOrNull()
        val free = width - if (valueText == null) 0 else valueText.maxIntrinsicWidth(Constraints.Infinity) + gap.roundToPx()
        val areBeside = valueText == null || nameText.minIntrinsicWidth(Constraints.Infinity) <= free
        val placedName = nameText.measure(Constraints(maxWidth = if (areBeside) free else width))
        val placedValue = valueText?.measure(Constraints(maxWidth = width))
        val valueHeight = placedValue?.height ?: 0
        val height = if (areBeside) maxOf(placedName.height, valueHeight) else placedName.height + valueHeight
        layout(width, height.coerceAtLeast(constraints.minHeight)) {
            if (areBeside) {
                placedName.placeRelative(0, (height - placedName.height) / 2)
                placedValue?.placeRelative(width - placedValue.width, (height - valueHeight) / 2)
            } else {
                placedName.placeRelative(0, 0)
                placedValue?.placeRelative(0, placedName.height)
            }
        }
    }
}
