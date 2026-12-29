package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_unit
import org.jetbrains.compose.resources.stringResource

/** The fixed list of units to choose an ingredient line's unit from. */
@Composable
internal fun UnitSheet(chosen: MeasurementUnit?, onChoose: (MeasurementUnit) -> Unit, onDismiss: () -> Unit) {
    val spacing = CsuporkaTheme.spacing
    AppSheet(onDismissRequest = onDismiss) {
        AppSheetHeader(title = stringResource(Res.string.recipe_form_unit))
        TileGrid(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.space22, top = spacing.space16, end = spacing.space22, bottom = spacing.space24),
        ) {
            MeasurementUnit.entries.forEach { unit ->
                OptionTile(label = stringResource(unit.label), isChosen = unit == chosen, onClick = { onChoose(unit) })
            }
        }
    }
}
