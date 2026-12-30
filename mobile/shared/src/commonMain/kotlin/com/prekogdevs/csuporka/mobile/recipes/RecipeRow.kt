package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Recipe Row": 62 high, 9 above and below, the category's icon 19 and its gaps (no tokens). */
private val RowMinHeight = 62.dp
private val RowVerticalPadding = 9.dp
private val NameGap = 3.dp
private val CategoryIconSize = 19.dp
private val CategoryIconGap = 5.dp

/**
 * A recipe in a list (Figma "Recipe Row"): its name, and below it all its categories. The row is one
 * button, and [inset] is its distance from both edges.
 */
@Composable
internal fun RecipeRow(recipe: RecipeSummary, inset: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = CsuporkaTheme.spacing
    val line = CsuporkaTheme.colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = ripple(), role = Role.Button, onClick = onClick)
            .padding(horizontal = inset)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .heightIn(min = RowMinHeight)
            .padding(vertical = RowVerticalPadding),
        verticalArrangement = Arrangement.spacedBy(NameGap, Alignment.CenterVertically),
    ) {
        Text(
            text = recipe.name,
            style = CsuporkaTheme.typography.bodyStrongSmall,
            color = CsuporkaTheme.colors.onSurface,
        )
        if (recipe.categories.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.space14),
                verticalArrangement = Arrangement.spacedBy(NameGap),
            ) {
                recipe.categories.sorted().forEach { CategoryName(it) }
            }
        }
    }
}

@Composable
private fun CategoryName(category: Category) {
    val color = CsuporkaTheme.colors.onSurfaceVariant
    Row(
        horizontalArrangement = Arrangement.spacedBy(CategoryIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(category.icon),
            contentDescription = null,
            modifier = Modifier.size(CategoryIconSize),
            tint = color,
        )
        Text(text = stringResource(category.label), style = CsuporkaTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun RecipeRowSamples() {
    fun recipe(name: String, vararg categories: Category) =
        RecipeSummary(RecipeId(Uuid.NIL), name, categories.toSet())
    val recipes = listOf(
        recipe("Bableves", Category.VEGETABLE_STEW, Category.MEAT),
        recipe("Gyümölcsleves"),
        recipe("Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", Category.POTATO),
        recipe("Minden, ami a hűtőben maradt", *Category.entries.toTypedArray()),
    )
    Column(Modifier.width(393.dp)) {
        recipes.forEach { RecipeRow(it, inset = CsuporkaTheme.layout.pageEdge, onClick = {}) }
    }
}

@Preview(name = "Recipe Row, light")
@Composable
private fun RecipeRowLightPreview() {
    CsuporkaPreview(darkTheme = false) { RecipeRowSamples() }
}

@Preview(name = "Recipe Row, dark")
@Composable
private fun RecipeRowDarkPreview() {
    CsuporkaPreview(darkTheme = true) { RecipeRowSamples() }
}
