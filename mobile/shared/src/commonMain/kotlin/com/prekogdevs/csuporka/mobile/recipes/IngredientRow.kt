package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_ingredient
import com.prekogdevs.csuporka.mobile.resources.recipe_form_ingredient_placeholder
import com.prekogdevs.csuporka.mobile.resources.recipe_form_line_incomplete
import com.prekogdevs.csuporka.mobile.resources.recipe_form_line_name_too_long
import com.prekogdevs.csuporka.mobile.resources.recipe_form_line_quantity_too_long
import com.prekogdevs.csuporka.mobile.resources.recipe_form_quantity
import com.prekogdevs.csuporka.mobile.resources.recipe_form_quantity_short
import com.prekogdevs.csuporka.mobile.resources.recipe_form_remove_line
import com.prekogdevs.csuporka.mobile.resources.recipe_form_unit
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Ingredient Row": the quantity and the unit are 62 wide, the X is 18 in a slot of 28. */
private val NarrowCellWidth = 62.dp
private val CellMinHeight = 42.dp
private val RemoveWidth = 28.dp
private val RemoveIconSize = 18.dp

/** Texts in the narrow columns shrink to this, because the columns do not grow with the text. */
private val NarrowMinFontSize = 8.sp

/** Shown in an empty quantity or unit cell. */
private const val EMPTY_CELL = "–"

/** The captions above the ingredient rows (Figma "Ingredient Header"). The cells carry their own names. */
@Composable
internal fun IngredientHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().semantics { hideFromAccessibility() },
        horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space6),
    ) {
        Caption(stringResource(Res.string.recipe_form_quantity_short), Modifier.width(NarrowCellWidth))
        Caption(stringResource(Res.string.recipe_form_unit), Modifier.width(NarrowCellWidth))
        Caption(stringResource(Res.string.recipe_form_ingredient), Modifier.weight(1f))
        Spacer(Modifier.width(RemoveWidth))
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier) {
    val style = CsuporkaTheme.typography.labelMicro
    Text(
        text = text,
        modifier = modifier,
        style = style,
        color = CsuporkaTheme.colors.onSurfaceFaint,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = NarrowMinFontSize, maxFontSize = style.fontSize),
    )
}

/**
 * An ingredient line of the form (Figma "Ingredient Row"): the quantity, the unit, which
 * [onUnitClick] lets the user choose, and the name. The cells of a [problem] are red, with the
 * reason below the row.
 */
@Composable
internal fun IngredientRow(
    line: IngredientFields,
    problem: LineProblem?,
    onUnitClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    quantityFocus: FocusRequester = remember { FocusRequester() },
) {
    val spacing = CsuporkaTheme.spacing
    val message = problem?.let { lineProblemText(it) }
    fun errorOf(cell: LineCell) = message?.takeIf { cell in problem.cells }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.space4)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.space6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InputCell(
                state = line.quantity,
                label = stringResource(Res.string.recipe_form_quantity),
                placeholder = EMPTY_CELL,
                error = errorOf(LineCell.QUANTITY),
                modifier = Modifier.width(NarrowCellWidth).focusRequester(quantityFocus),
            )
            UnitCell(
                unit = line.unit,
                error = errorOf(LineCell.UNIT),
                onClick = onUnitClick,
                modifier = Modifier.width(NarrowCellWidth),
            )
            InputCell(
                state = line.name,
                label = stringResource(Res.string.recipe_form_ingredient),
                placeholder = stringResource(Res.string.recipe_form_ingredient_placeholder),
                error = errorOf(LineCell.NAME),
                modifier = Modifier.weight(1f),
            )
            RemoveButton(onRemoveClick)
        }
        if (message != null) {
            Text(
                text = message,
                modifier = Modifier.semantics { hideFromAccessibility() },
                style = CsuporkaTheme.typography.labelSmall,
                color = CsuporkaTheme.colors.rust,
            )
        }
    }
}

@Composable
private fun lineProblemText(problem: LineProblem): String = when (problem) {
    is LineProblem.Incomplete -> stringResource(Res.string.recipe_form_line_incomplete)
    is LineProblem.TooLong -> stringResource(
        if (problem.cell == LineCell.QUANTITY) {
            Res.string.recipe_form_line_quantity_too_long
        } else {
            Res.string.recipe_form_line_name_too_long
        },
        problem.max,
    )
}

/** Figma "Input Cell". */
@Composable
private fun InputCell(
    state: TextFieldState,
    label: String,
    placeholder: String,
    error: String?,
    modifier: Modifier,
) {
    val colors = CsuporkaTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    BasicTextField(
        state = state,
        modifier = modifier.semantics {
            contentDescription = label
            if (error != null) error(error)
        },
        textStyle = CsuporkaTheme.typography.bodyItem.copy(color = colors.onSurface),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
        ),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(colors.honey),
        interactionSource = interactionSource,
        decorator = { field ->
            CellBox(isError = error != null, isFocused = isFocused) {
                if (state.text.isEmpty()) CellPlaceholder(placeholder)
                field()
            }
        },
    )
}

@Composable
private fun UnitCell(unit: MeasurementUnit?, error: String?, onClick: () -> Unit, modifier: Modifier) {
    val label = stringResource(Res.string.recipe_form_unit)
    val unitLabel = unit?.let { stringResource(it.label) }
    CellBox(
        isError = error != null,
        isFocused = false,
        modifier = modifier
            .clip(fieldShape)
            .clickable(role = Role.DropdownList, onClick = onClick)
            .semantics {
                contentDescription = label
                if (unitLabel != null) stateDescription = unitLabel
                if (error != null) error(error)
            },
    ) {
        if (unitLabel == null) {
            CellPlaceholder(EMPTY_CELL)
        } else {
            val style = CsuporkaTheme.typography.bodyItem
            Text(
                text = unitLabel,
                modifier = Modifier.semantics { hideFromAccessibility() },
                style = style,
                color = CsuporkaTheme.colors.onSurface,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = NarrowMinFontSize, maxFontSize = style.fontSize),
            )
        }
    }
}

@Composable
private fun CellPlaceholder(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { hideFromAccessibility() },
        style = CsuporkaTheme.typography.bodyRegular,
        color = CsuporkaTheme.colors.onSurfaceFaint,
        maxLines = 1,
    )
}

/** The cell's frame, with the colors that the Field has in the same states. */
@Composable
private fun CellBox(
    isError: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val shape = fieldShape
    val border = when {
        isError -> colors.rust
        isFocused -> colors.onSurface
        else -> colors.outline
    }
    val shadow = if (isFocused && !isError) CsuporkaTheme.shadows.buttonHoney else null
    Box(
        modifier = modifier
            .then(if (shadow != null) Modifier.csuporkaShadow(shadow, shape) else Modifier)
            .background(colors.textFieldContainer, shape)
            .border(CsuporkaTheme.strokes.default, border, shape)
            .heightIn(min = CellMinHeight)
            .padding(horizontal = spacing.space10, vertical = spacing.space8),
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

@Composable
private fun RemoveButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = RemoveWidth, height = CellMinHeight)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(CsuporkaIcons.close),
            contentDescription = stringResource(Res.string.recipe_form_remove_line),
            modifier = Modifier.size(RemoveIconSize),
            tint = CsuporkaTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun RowSamples() {
    val incomplete = IngredientFields(1, IngredientLine("1", MeasurementUnit.PINCH, "")).apply { unit = null }
    Column(Modifier.width(295.dp), verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space6)) {
        IngredientHeader()
        IngredientRow(IngredientFields(0, IngredientLine("500", MeasurementUnit.PINCH, "Vöröshagyma")), null, {}, {})
        IngredientRow(IngredientFields(2), null, {}, {})
        IngredientRow(incomplete, LineProblem.Incomplete(setOf(LineCell.UNIT, LineCell.NAME)), {}, {})
    }
}

@Preview(name = "Ingredient rows, light")
@Composable
private fun RowsLightPreview() = CsuporkaPreview(darkTheme = false) { RowSamples() }

@Preview(name = "Ingredient rows, dark")
@Composable
private fun RowsDarkPreview() = CsuporkaPreview(darkTheme = true) { RowSamples() }
