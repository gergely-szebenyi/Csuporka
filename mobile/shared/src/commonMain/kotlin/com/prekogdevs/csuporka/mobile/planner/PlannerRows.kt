package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_add_recipe
import com.prekogdevs.csuporka.mobile.resources.planner_last_week
import com.prekogdevs.csuporka.mobile.resources.planner_next_week
import com.prekogdevs.csuporka.mobile.resources.planner_no_recipe
import com.prekogdevs.csuporka.mobile.resources.planner_past_empty
import com.prekogdevs.csuporka.mobile.resources.planner_title
import com.prekogdevs.csuporka.mobile.resources.planner_today
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Day Row": sizes without a token. */
private val DayColumnWidth = 46.dp
private val RowGap = 11.dp
private val DayIconSize = 26.dp
private val DayColumnMinFontSize = 9.sp

/**
 * A day (Figma "Day Row"): its weekday, or "ma" for today, and its date on the left, and its recipe, muted
 * when it continues the day before. Today is in the brand color. An empty day invites to add a
 * recipe. A past day is faint and invites to nothing. It is a button only when it has a recipe.
 */
@Composable
internal fun DayRow(
    day: PlannerDay,
    isToday: Boolean,
    onRecipeClick: (RecipeSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CsuporkaTheme.layout.pageEdge)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .dayButton(day, onRecipeClick)
            .heightIn(min = CsuporkaTheme.layout.rowMin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayColumn(
            label = if (isToday) stringResource(Res.string.planner_today) else weekdayShort(day.date),
            labelColor = if (isToday) colors.brand else colors.onSurfaceFaint,
            date = day.date.day,
            dateColor = when {
                isToday -> colors.brand
                day.isPast -> colors.onSurfaceFaint
                else -> colors.onSurface
            },
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = CsuporkaTheme.spacing.space8),
            horizontalArrangement = Arrangement.spacedBy(RowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (day.recipe == null && day.isPast) {
                Text(
                    text = stringResource(Res.string.planner_past_empty),
                    modifier = Modifier.weight(1f),
                    color = colors.onSurfaceFaint,
                    style = typography.bodyItem,
                )
            } else if (day.recipe == null) {
                Icon(painterResource(CsuporkaIcons.plusc), contentDescription = null, Modifier.size(DayIconSize), colors.onSurfaceFaint)
                Text(
                    text = stringResource(Res.string.planner_add_recipe),
                    modifier = Modifier.weight(1f),
                    color = colors.onSurfaceFaint,
                    style = typography.bodyItem,
                )
            } else {
                val color = when {
                    day.isPast -> colors.onSurfaceFaint
                    isToday -> colors.brand
                    day.isContinued -> colors.onSurfaceVariant
                    else -> colors.onSurface
                }
                RecipeIcon(day.recipe, DayIconSize, color)
                Text(
                    text = day.recipe.name,
                    modifier = Modifier.weight(1f),
                    color = color,
                    style = when {
                        day.isPast -> typography.bodyItem
                        day.isContinued -> typography.bodyRegular
                        else -> typography.bodyStrong
                    },
                )
            }
        }
    }
}

/** The two texts shrink to fit the column when the system text is large, because it does not grow. */
@Composable
private fun DayColumn(label: String, labelColor: Color, date: Int, dateColor: Color) {
    Column(Modifier.width(DayColumnWidth)) {
        DayColumnText(label, CsuporkaTheme.typography.labelMicro, labelColor)
        DayColumnText(date.toString(), CsuporkaTheme.typography.displayNote, dateColor)
    }
}

@Composable
private fun DayColumnText(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        style = style,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = DayColumnMinFontSize, maxFontSize = style.fontSize),
    )
}

/** The icon of the recipe's first category; without one its place stays empty, as in the collection. */
@Composable
private fun RecipeIcon(recipe: RecipeSummary, size: Dp, color: Color) {
    val category = recipe.categories.minOrNull()
    if (category == null) {
        Spacer(Modifier.size(size))
    } else {
        Icon(painterResource(category.icon), contentDescription = null, Modifier.size(size), color)
    }
}

/**
 * Makes the row one element for screen readers, with the whole date and the recipe, and a button
 * when there is a recipe to open.
 */
@Composable
private fun Modifier.dayButton(day: PlannerDay, onRecipeClick: (RecipeSummary) -> Unit): Modifier {
    val recipe = day.recipe
    val description = listOf(
        fullDate(day.date),
        recipe?.name ?: stringResource(if (day.isPast) Res.string.planner_past_empty else Res.string.planner_no_recipe),
    ).joinToString(" ")
    val button = if (recipe == null) {
        Modifier
    } else {
        Modifier.clickable(interactionSource = null, indication = ripple(), role = Role.Button) { onRecipeClick(recipe) }
    }
    // The button comes first, because clearing removes the semantics that follow it.
    return this then button.clearAndSetSemantics { contentDescription = description }
}

/** The name and the dates of the week that starts on [monday] (Figma "Week Label"). An older week has no [name]. */
@Composable
internal fun WeekBreak(monday: LocalDate, name: WeekName, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CsuporkaTheme.layout.pageEdge)
            .padding(top = spacing.space22, bottom = spacing.space4)
            .semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.spacedBy(spacing.space8),
    ) {
        val label = when (name) {
            WeekName.NEXT -> Res.string.planner_next_week
            WeekName.THIS -> Res.string.planner_title
            WeekName.LAST -> Res.string.planner_last_week
            WeekName.OLDER -> null
        }
        if (label != null) {
            Text(
                text = stringResource(label),
                modifier = Modifier.alignByBaseline(),
                color = colors.onSurface,
                style = CsuporkaTheme.typography.displaySection,
            )
        }
        Text(
            text = weekRange(monday),
            modifier = Modifier.alignByBaseline(),
            color = colors.onSurfaceVariant,
            style = CsuporkaTheme.typography.labelSmall,
        )
    }
}

private fun previewDay(day: Int, name: String?, category: Category? = null, isContinued: Boolean = false) = PlannerDay(
    date = LocalDate(2026, 12, day),
    recipe = name?.let { RecipeSummary(RecipeId(Uuid.NIL), it, setOfNotNull(category)) },
    isContinued = isContinued,
)

@Composable
private fun PlannerRowsSamples() {
    Column(Modifier.width(393.dp)) {
        WeekBreak(LocalDate(2026, 11, 16), WeekName.OLDER)
        DayRow(previewDay(3, "Tejfölös hal", Category.FISH).copy(isPast = true), isToday = false, onRecipeClick = {})
        DayRow(previewDay(4, null).copy(isPast = true), isToday = false, onRecipeClick = {})
        DayRow(previewDay(5, "Lencsefőzelék fasírttal", Category.VEGETABLE_STEW), isToday = true, onRecipeClick = {})
        DayRow(previewDay(5, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", Category.POTATO), isToday = true, onRecipeClick = {})
        DayRow(previewDay(5, null), isToday = true, onRecipeClick = {})
        DayRow(previewDay(6, "Rántott hal krumplipürével", Category.FISH), isToday = false, onRecipeClick = {})
        WeekBreak(LocalDate(2026, 12, 7), WeekName.NEXT)
        DayRow(previewDay(7, "Rántott hal krumplipürével", Category.FISH, isContinued = true), isToday = false, onRecipeClick = {})
        DayRow(previewDay(9, null), isToday = false, onRecipeClick = {})
        DayRow(previewDay(11, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta"), isToday = false, onRecipeClick = {})
    }
}

@Preview(name = "Planner rows, light")
@Composable
private fun PlannerRowsLightPreview() {
    CsuporkaPreview(darkTheme = false) { PlannerRowsSamples() }
}

@Preview(name = "Planner rows, dark")
@Composable
private fun PlannerRowsDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PlannerRowsSamples() }
}
