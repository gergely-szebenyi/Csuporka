package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_nothing_found
import org.jetbrains.compose.resources.stringResource

/**
 * The rows of the recipes that a search [found], or the text that there is none, [inset] from both
 * edges. The collection and the picker share them.
 */
internal fun LazyListScope.recipeRows(
    found: List<RecipeSummary>,
    inset: Dp,
    onRecipeClick: (RecipeSummary) -> Unit,
) {
    if (found.isEmpty()) {
        item(key = "nothing found") {
            Text(
                text = stringResource(Res.string.recipes_nothing_found),
                modifier = Modifier
                    .padding(start = inset, top = CsuporkaTheme.spacing.space28, end = inset)
                    .semantics { heading() },
                style = CsuporkaTheme.typography.displaySheet,
                color = CsuporkaTheme.colors.onSurface,
            )
        }
    }
    // The ID as a string, because Android can save only simple keys.
    items(found, key = { it.id.value.toString() }) { recipe ->
        RecipeRow(recipe = recipe, inset = inset, onClick = { onRecipeClick(recipe) })
    }
}
