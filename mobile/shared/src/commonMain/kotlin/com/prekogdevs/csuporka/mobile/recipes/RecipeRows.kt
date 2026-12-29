package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_nothing_found
import org.jetbrains.compose.resources.stringResource

/**
 * The rows of the recipes that a search [found], each new letter in the margin, or the text that
 * there is none. The collection and the picker share them.
 */
internal fun LazyListScope.recipeRows(found: List<RecipeSummary>, onRecipeClick: (RecipeSummary) -> Unit) {
    if (found.isEmpty()) {
        item(key = "nothing found") {
            val spacing = CsuporkaTheme.spacing
            Text(
                text = stringResource(Res.string.recipes_nothing_found),
                modifier = Modifier
                    .padding(start = CsuporkaTheme.layout.contentInset, top = spacing.space28, end = spacing.space16)
                    .semantics { heading() },
                style = CsuporkaTheme.typography.displaySheet,
                color = CsuporkaTheme.colors.onSurface,
            )
        }
    }
    // The ID as a string, because Android can save only simple keys.
    itemsIndexed(found, key = { _, recipe -> recipe.id.value.toString() }) { index, recipe ->
        val letter = recipeLetter(recipe.name)
        val letterAbove = found.getOrNull(index - 1)?.let { recipeLetter(it.name) }
        RecipeRow(
            recipe = recipe,
            letter = letter.takeIf { it != letterAbove },
            onClick = { onRecipeClick(recipe) },
        )
    }
}
