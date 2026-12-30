package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_add_recipe
import com.prekogdevs.csuporka.mobile.resources.planner_earlier
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_failed
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_label
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_loading
import com.prekogdevs.csuporka.mobile.resources.planner_last_week
import com.prekogdevs.csuporka.mobile.resources.planner_next_week
import com.prekogdevs.csuporka.mobile.resources.planner_no_recipe
import com.prekogdevs.csuporka.mobile.resources.planner_past_empty
import com.prekogdevs.csuporka.mobile.resources.planner_title
import com.prekogdevs.csuporka.mobile.resources.planner_today
import com.prekogdevs.csuporka.mobile.resources.planner_todays_lunch
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma "Day Row" and "Today Row": sizes without a token. */
private val MarginEndPadding = 11.dp
private val RowGap = 11.dp
private val DayIconSize = 26.dp
private val DayPlusSize = 28.dp
private val TodayIconSize = 34.dp
private val TodayPlusSize = 26.dp
private val StickyWidth = 296.dp
private val StickyCorner = 4.dp
private val TapeWidth = 78.dp
private val TapeHeight = 22.dp
private val HighlightTop = 13.dp
private val HighlightBottom = 22.dp
private val HighlightLineHeight = 24.dp
private const val StickyRotation = -1.2f
private const val TapeRotation = 3f
private val MarginMinFontSize = 9.sp

/** Figma "Week Break": the double rule. */
private val DoubleRuleHeight = 5.dp
private val DoubleRuleTop = 2.dp
private val DoubleRuleBottom = 1.2.dp

/**
 * A day before or after today (Figma "Day Row"): its weekday and date in the margin, and its recipe, muted
 * when it continues the day before. An empty day invites to add a recipe, in honey when
 * [isNewHousehold]. A past day is faint and invites to nothing. It is a button only when it has a recipe.
 */
@Composable
internal fun DayRow(
    day: PlannerDay,
    isNewHousehold: Boolean,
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
            .padding(end = CsuporkaTheme.spacing.space16)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .dayButton(day, onRecipeClick)
            .heightIn(min = CsuporkaTheme.layout.rowMin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayMargin(weekdayShort(day.date), colors.onSurfaceFaint, day.date.day, typography.displayNote, if (day.isPast) colors.onSurfaceFaint else colors.onSurface)
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = CsuporkaTheme.spacing.space14, top = CsuporkaTheme.spacing.space8, bottom = CsuporkaTheme.spacing.space8),
            horizontalArrangement = Arrangement.spacedBy(RowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (day.recipe == null && day.isPast) {
                Text(
                    text = stringResource(Res.string.planner_past_empty),
                    modifier = Modifier.weight(1f),
                    color = colors.onSurfaceFaint,
                    style = typography.handSmall,
                )
            } else if (day.recipe == null) {
                val color = if (isNewHousehold) colors.honeyText else colors.onSurfaceFaint
                Plus(color, DayPlusSize)
                Text(
                    text = stringResource(Res.string.planner_add_recipe),
                    modifier = Modifier.weight(1f),
                    color = color,
                    style = typography.handDefault,
                )
            } else {
                RecipeIcon(day.recipe, DayIconSize, if (day.isPast) colors.onSurfaceFaint else colors.onSurface)
                Text(
                    text = day.recipe.name,
                    modifier = Modifier.weight(1f),
                    color = when {
                        day.isPast -> colors.onSurfaceFaint
                        day.isContinued -> colors.onSurfaceVariant
                        else -> colors.onSurface
                    },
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

/** Today on a taped sticky note (Figma "Today Row"). It is a button only when it has a recipe. */
@Composable
internal fun TodayRow(day: PlannerDay, onRecipeClick: (RecipeSummary) -> Unit, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = spacing.space16)
            .dayButton(day, onRecipeClick, note = stringResource(Res.string.planner_todays_lunch))
            .padding(top = spacing.space12, bottom = spacing.space14),
        horizontalArrangement = Arrangement.spacedBy(spacing.space10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayMargin(
            label = stringResource(Res.string.planner_today),
            labelColor = colors.brand,
            date = day.date.day,
            dateStyle = CsuporkaTheme.typography.displayHero,
            dateColor = colors.brand,
        )
        Sticky(day.recipe, Modifier.weight(1f, fill = false).widthIn(max = StickyWidth))
    }
}

@Composable
private fun Sticky(recipe: RecipeSummary?, modifier: Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val shape = RoundedCornerShape(topStart = radius.xs, topEnd = radius.lg, bottomEnd = StickyCorner, bottomStart = radius.sm)
    Box(modifier.rotate(StickyRotation)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .csuporkaShadow(CsuporkaTheme.shadows.sticky, shape)
                .background(colors.noteContainer, shape)
                .padding(start = spacing.space14, top = spacing.space16, end = spacing.space14, bottom = spacing.space14),
            verticalArrangement = Arrangement.spacedBy(spacing.space6),
        ) {
            Text(stringResource(Res.string.planner_todays_lunch), color = colors.rust, style = CsuporkaTheme.typography.handSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.space10),
                verticalAlignment = if (recipe == null) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (recipe == null) {
                    Plus(colors.honeyText, TodayPlusSize)
                    Text(
                        text = stringResource(Res.string.planner_add_recipe),
                        modifier = Modifier.weight(1f),
                        color = colors.honeyText,
                        style = CsuporkaTheme.typography.displayNote,
                    )
                } else {
                    RecipeIcon(recipe, TodayIconSize, colors.onSurface)
                    HighlightedName(recipe.name, Modifier.weight(1f))
                }
            }
        }
        Icon(
            painter = painterResource(CsuporkaIcons.Decor.tape),
            contentDescription = null,
            tint = colors.tape,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -spacing.space10)
                .rotate(TapeRotation)
                .size(TapeWidth, TapeHeight),
        )
    }
}

/** The recipe's name with the highlighter behind each of its lines. */
@Composable
private fun HighlightedName(name: String, modifier: Modifier) {
    val highlight = CsuporkaTheme.colors.highlight
    val style = CsuporkaTheme.typography.displayNote
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = name,
        modifier = modifier.fillMaxWidth().drawBehind {
            val lines = layout ?: return@drawBehind
            repeat(lines.lineCount) { line ->
                // Each line is marked where Figma marks the first one, and the marker grows with the text.
                val scale = style.lineHeight.toPx() / HighlightLineHeight.toPx()
                val lineOffset = lines.getLineBaseline(line) - lines.getLineBaseline(0)
                val top = lineOffset + HighlightTop.toPx() * scale
                val bottom = lineOffset + HighlightBottom.toPx() * scale
                drawRect(highlight, topLeft = Offset(0f, top), size = Size(size.width, bottom - top))
            }
        },
        color = CsuporkaTheme.colors.onSurface,
        style = style,
        onTextLayout = { layout = it },
    )
}

/** The two texts shrink to fit the margin when the system text is large, because it does not grow. */
@Composable
private fun DayMargin(label: String, labelColor: Color, date: Int, dateStyle: TextStyle, dateColor: Color) {
    Column(Modifier.width(CsuporkaTheme.layout.marginLine).padding(end = MarginEndPadding)) {
        MarginText(label, CsuporkaTheme.typography.labelMicro, labelColor)
        MarginText(date.toString(), dateStyle, dateColor)
    }
}

@Composable
private fun MarginText(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        style = style,
        textAlign = TextAlign.End,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = MarginMinFontSize, maxFontSize = style.fontSize),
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

@Composable
private fun Plus(color: Color, size: Dp) {
    Icon(painterResource(CsuporkaIcons.plusc), contentDescription = null, Modifier.size(size), color)
}

/**
 * Makes the row one element for screen readers, with the whole date and the recipe, and a button
 * when there is a recipe to open. [note] is read between the two.
 */
@Composable
private fun Modifier.dayButton(
    day: PlannerDay,
    onRecipeClick: (RecipeSummary) -> Unit,
    note: String? = null,
): Modifier {
    val recipe = day.recipe
    val description = listOfNotNull(
        fullDate(day.date),
        note,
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

/**
 * The way to older days above the list (Figma "Earlier Hint"). While they load it says so instead,
 * and after a failure the reason stands below it.
 */
@Composable
internal fun EarlierHint(isLoading: Boolean, hasFailed: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val label = stringResource(Res.string.planner_earlier_label)
    val button = if (isLoading) {
        Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    } else {
        Modifier
            .clickable(interactionSource = null, indication = ripple(), role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
    }
    Column(modifier.fillMaxWidth()) {
        Box(
            modifier = button
                .fillMaxWidth()
                .heightIn(min = CsuporkaTheme.layout.touchTarget)
                .padding(start = CsuporkaTheme.layout.contentInset, top = spacing.space8, end = spacing.space16, bottom = spacing.space6),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = stringResource(if (isLoading) Res.string.planner_earlier_loading else Res.string.planner_earlier),
                color = colors.onSurfaceFaint,
                style = CsuporkaTheme.typography.handSmall,
            )
        }
        if (hasFailed) {
            AppNote(
                text = stringResource(Res.string.planner_earlier_failed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = CsuporkaTheme.layout.contentInset, end = spacing.space16, bottom = spacing.space8)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                tone = NoteTone.Rust,
            )
        }
    }
}

/** The line before the week that starts on [monday] (Figma "Week Break"). An older week has no [name]. */
@Composable
internal fun WeekBreak(monday: LocalDate, name: WeekName, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val ink = colors.onSurface
    Column(modifier.fillMaxWidth().padding(end = spacing.space16)) {
        FlowRow(
            modifier = Modifier
                .padding(start = CsuporkaTheme.layout.contentInset, top = spacing.space18, bottom = spacing.space6)
                .semantics(mergeDescendants = true) { heading() },
            horizontalArrangement = Arrangement.spacedBy(spacing.space10),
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
                    color = ink,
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
        Spacer(
            Modifier.fillMaxWidth().height(DoubleRuleHeight).drawBehind {
                drawRect(ink, size = Size(size.width, DoubleRuleTop.toPx()))
                drawBottomLine(ink, DoubleRuleBottom)
            },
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
        EarlierHint(isLoading = false, hasFailed = true, onClick = {})
        WeekBreak(LocalDate(2026, 11, 16), WeekName.OLDER)
        DayRow(previewDay(3, "Tejfölös hal", Category.FISH).copy(isPast = true), isNewHousehold = false, onRecipeClick = {})
        DayRow(previewDay(4, null).copy(isPast = true), isNewHousehold = false, onRecipeClick = {})
        TodayRow(previewDay(5, "Lencsefőzelék fasírttal", Category.VEGETABLE_STEW), onRecipeClick = {})
        TodayRow(previewDay(5, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", Category.POTATO), onRecipeClick = {})
        TodayRow(previewDay(5, null), onRecipeClick = {})
        DayRow(previewDay(6, "Rántott hal krumplipürével", Category.FISH), isNewHousehold = false, onRecipeClick = {})
        WeekBreak(LocalDate(2026, 12, 7), WeekName.NEXT)
        DayRow(previewDay(7, "Rántott hal krumplipürével", Category.FISH, isContinued = true), isNewHousehold = false, onRecipeClick = {})
        DayRow(previewDay(9, null), isNewHousehold = false, onRecipeClick = {})
        DayRow(previewDay(10, null), isNewHousehold = true, onRecipeClick = {})
        DayRow(previewDay(11, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta"), isNewHousehold = false, onRecipeClick = {})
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
