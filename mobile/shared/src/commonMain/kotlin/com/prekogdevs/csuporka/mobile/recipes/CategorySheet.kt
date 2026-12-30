package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_categories
import org.jetbrains.compose.resources.stringResource

/** The categories of a recipe. Each tap counts at once, and the sheet stays open for the next one. */
@Composable
internal fun CategorySheet(chosen: Set<Category>, onToggle: (Category) -> Unit, onDismiss: () -> Unit) {
    val spacing = CsuporkaTheme.spacing
    AppSheet(onDismissRequest = onDismiss) {
        AppSheetHeader(title = stringResource(Res.string.recipe_form_categories))
        TileGrid(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.space22, top = spacing.space16, end = spacing.space22, bottom = spacing.space24),
        ) {
            Category.entries.forEach { category ->
                CategoryTile(category, isChosen = category in chosen, onToggle = { onToggle(category) })
            }
        }
    }
}
