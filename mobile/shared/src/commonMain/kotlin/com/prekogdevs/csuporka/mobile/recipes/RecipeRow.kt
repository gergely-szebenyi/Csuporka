package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource

/** Figma "Recipe Row": 50 high, the letter 11 before the margin line, the icon 24 (no tokens). */
private val RowMinHeight = 50.dp
private val LetterEndPadding = 11.dp
private val LetterMinFontSize = 11.sp
private val CategoryIconSize = 24.dp
private val IconGap = 11.dp

/**
 * A recipe in the collection (Figma "Recipe Row"): the [letter] in the margin when a new one
 * starts here, the icon of the recipe's first category, and the name. A recipe without a category
 * keeps the icon's place empty, so the names stay in line.
 *
 * The [letter] is not part of the button, so screen readers announce the button with the name
 * alone.
 */
@Composable
internal fun RecipeRow(
    recipe: RecipeSummary,
    letter: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = CsuporkaTheme.spacing.space16)
            .drawBehind { drawBottomLine(line, lineWidth) },
        contentAlignment = Alignment.CenterStart,
    ) {
        if (letter != null) MarginLetter(letter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = null, indication = ripple(), role = Role.Button, onClick = onClick)
                .heightIn(min = RowMinHeight)
                .padding(start = CsuporkaTheme.layout.contentInset),
            horizontalArrangement = Arrangement.spacedBy(IconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIcon(recipe.categories.minOrNull())
            Text(
                text = recipe.name,
                modifier = Modifier.weight(1f),
                style = CsuporkaTheme.typography.bodyStrongSmall,
                color = colors.onSurface,
            )
        }
    }
}

/** It shrinks to fit the margin when the system text is large, because the margin does not grow. */
@Composable
private fun MarginLetter(letter: String) {
    val style = CsuporkaTheme.typography.displayDialog
    Text(
        text = letter,
        modifier = Modifier.width(CsuporkaTheme.layout.marginColumn).padding(end = LetterEndPadding),
        style = style,
        color = CsuporkaTheme.colors.brand,
        textAlign = TextAlign.End,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = LetterMinFontSize, maxFontSize = style.fontSize),
    )
}

@Composable
private fun CategoryIcon(category: Category?) {
    if (category == null) {
        Spacer(Modifier.size(CategoryIconSize))
        return
    }
    Icon(
        painter = painterResource(category.icon),
        contentDescription = null,
        tint = CsuporkaTheme.colors.onSurface,
        modifier = Modifier.size(CategoryIconSize),
    )
}

@Composable
private fun RecipeRowSamples() {
    fun recipe(name: String, vararg categories: Category) =
        RecipeSummary(RecipeId(Uuid.NIL), name, categories.toSet())
    Column(Modifier.width(393.dp)) {
        RecipeRow(recipe("Bableves", Category.VEGETABLE_STEW), letter = "B", onClick = {})
        RecipeRow(recipe("Brassói aprópecsenye", Category.POTATO, Category.MEAT), letter = null, onClick = {})
        RecipeRow(recipe("Gyümölcsleves"), letter = "Gy", onClick = {})
        RecipeRow(
            recipe("Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", Category.POTATO),
            letter = "R",
            onClick = {},
        )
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
