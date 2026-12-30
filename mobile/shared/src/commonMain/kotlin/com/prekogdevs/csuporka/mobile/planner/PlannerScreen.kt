package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.LoadingRing
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntryId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_failed
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_label
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_loading
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_title
import com.prekogdevs.csuporka.mobile.resources.planner_load_failed
import com.prekogdevs.csuporka.mobile.resources.planner_loading
import com.prekogdevs.csuporka.mobile.resources.planner_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.planner_title
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** From this window height, divided by the text scale, the header stays above the days (D4). */
private val FixedHeaderFrom = 560.dp

/** As large as the icon that it replaces. */
private val SpinnerSize = 24.dp

@Composable
internal fun PlannerRoot(
    onRecipeClick: (RecipeId) -> Unit,
    deletions: Int = 0,
    viewModel: PlannerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs each time the screen appears, also when the user comes back to it, and after each
    // of the [deletions] of recipes beside it.
    LaunchedEffect(viewModel, deletions) { viewModel.onAction(PlannerAction.OnShow) }
    PlannerScreen(state, viewModel::onAction, onRecipeClick)
}

/**
 * The household's plan from today to six days later, and the past days that the user asked for
 * (Figma 2.1, 2.2 and 2.3). Today is the one in the plan, so before the first plan the title has no
 * date.
 */
@Composable
internal fun PlannerScreen(
    state: PlannerState,
    onAction: (PlannerAction) -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
) {
    // Remembered here, so that the list keeps its place while another state is shown.
    val listState = rememberLazyListState()
    val pageEdge = CsuporkaTheme.layout.pageEdge
    AppPage {
        if (state.plan == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                AppPageTitle(title = stringResource(Res.string.planner_title), startInset = pageEdge)
                if (state.error == null) {
                    AppLoading(caption = stringResource(Res.string.planner_loading), startInset = pageEdge)
                } else {
                    AppLoadFailed(
                        title = stringResource(Res.string.planner_load_failed),
                        error = state.error,
                        onRetryClick = { onAction(PlannerAction.OnRetryClick) },
                        startInset = pageEdge,
                    )
                }
            }
        } else {
            AppPullToRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { onAction(PlannerAction.OnRefresh) },
            ) {
                Days(state, state.plan, listState, onEarlierClick = { onAction(PlannerAction.OnEarlierClick) }, onRecipeClick)
            }
        }
    }
}

@Composable
private fun Days(
    state: PlannerState,
    plan: Plan,
    listState: LazyListState,
    onEarlierClick: () -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
) {
    val today = plan.today
    val days = remember(plan, state.past, state.pastFrom) { plan.plannerDays(state.pastFrom ?: today, state.past) }
    val weekBreaks = remember(days) { days.weekBreaks(today) }
    val hasRecipes = remember(days) { days.any { it.recipe != null } }
    ScrollToAddedDays(state.pastFrom, itemCount = days.size, listState)
    // Changes only when another day becomes the first one, not with every scrolled pixel.
    val firstDay by remember(listState, today) { derivedStateOf { listState.firstDay(today) } }
    val message = when {
        state.error != null -> Res.string.planner_refresh_failed
        state.hasPastFailed -> Res.string.planner_earlier_failed
        else -> null
    }
    val header = @Composable {
        PlannerHeader(days.headerDays(firstDay, today), today, hasRecipes, state.isLoadingPast, message, onEarlierClick)
    }
    val isHeaderFixed = LocalWindowInfo.current.containerDpSize.height / LocalDensity.current.fontScale >= FixedHeaderFrom
    Column(Modifier.fillMaxSize()) {
        if (isHeaderFixed) Box(Modifier.neverShrinks(hasRecipes, message)) { header() }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            state = listState,
            contentPadding = PaddingValues(bottom = CsuporkaTheme.spacing.space24),
        ) {
            if (!isHeaderFixed) item(key = "header") { header() }
            // The date as a string, because Android can save only simple keys.
            items(days, key = { it.date.toString() }) { day ->
                Column {
                    weekBreaks[day.date]?.let { WeekBreak(day.date, it) }
                    DayRow(day, isToday = day.date == today, onRecipeClick = { onRecipeClick(it.id) })
                }
            }
        }
    }
}

/**
 * Scrolls to the start of the list when [pastFrom] moves to an earlier day, because the list keeps
 * its first visible day in place when older ones are added above it. The day it scrolled to last is
 * saved, so coming back to the screen does not scroll.
 */
@Composable
private fun ScrollToAddedDays(pastFrom: LocalDate?, itemCount: Int, listState: LazyListState) {
    var shownFrom by rememberSaveable { mutableStateOf(pastFrom?.toEpochDays()) }
    val isStill = CsuporkaTheme.reducedMotion
    LaunchedEffect(pastFrom) {
        val from = pastFrom?.toEpochDays()
        val shown = shownFrom
        shownFrom = from
        if (from == null || (shown != null && from >= shown)) return@LaunchedEffect
        // Only once the list has the added days does it know that its start has moved.
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it >= itemCount }
        if (isStill) listState.scrollToItem(0) else listState.animateScrollToItem(0)
    }
}

/**
 * The date of the first day on the screen. At the end of the list it is [today]: on a high screen
 * past days are still visible there, and the user could not scroll on to this week.
 */
private fun LazyListState.firstDay(today: LocalDate): LocalDate {
    if (canScrollBackward && !canScrollForward) return today
    return layoutInfo.visibleItemsInfo
        .firstNotNullOfOrNull { item -> (item.key as? String)?.let(LocalDate.Formats.ISO::parseOrNull) }
        ?: today
}

/**
 * Keeps the header as high as it has been in this window with the same parts. A header that gets
 * lower, for example when a shorter date takes one line less, moves the end of the list, which
 * decides the title: at the end of the list the two titles would replace each other forever.
 */
@Composable
private fun Modifier.neverShrinks(hasVariety: Boolean, message: StringResource?): Modifier {
    val window = LocalWindowInfo.current.containerDpSize
    val highest = remember(window, LocalDensity.current, hasVariety, message) { HeaderHeight() }
    return layout { measurable, constraints ->
        val header = measurable.measure(constraints)
        highest.px = maxOf(highest.px, header.height)
        layout(header.width, highest.px) { header.place(0, 0) }
    }
}

/** Not a state: only the layout that writes it reads it. */
private class HeaderHeight(var px: Int = 0)

/**
 * The title and the variety of the seven [days] on the screen, which start today or on a past day,
 * and the [message] of what failed. Without [hasVariety] the days follow the title.
 */
@Composable
private fun PlannerHeader(
    days: List<PlannerDay>,
    today: LocalDate,
    hasVariety: Boolean,
    isLoadingPast: Boolean,
    message: StringResource?,
    onEarlierClick: () -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val pageEdge = CsuporkaTheme.layout.pageEdge
    val variety = remember(days) { days.variety() }
    val isPast = days.first().isPast
    // The space below keeps the scrolled days off the names.
    Column(Modifier.padding(bottom = spacing.space10)) {
        Row(verticalAlignment = Alignment.Bottom) {
            AppPageTitle(
                title = stringResource(if (isPast) Res.string.planner_earlier_title else Res.string.planner_title),
                modifier = Modifier.weight(1f),
                date = if (isPast) dateRange(days.first().date, days.last().date) else fullDate(today),
                startInset = pageEdge,
            )
            Box(Modifier.padding(end = spacing.space16)) { EarlierButton(isLoadingPast, onEarlierClick) }
        }
        if (message != null) {
            AppNote(
                text = stringResource(message),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = pageEdge, top = spacing.space14, end = pageEdge)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                tone = NoteTone.Rust,
            )
        }
        if (hasVariety) {
            VarietyBlock(
                variety = variety,
                modifier = Modifier.fillMaxWidth().padding(start = pageEdge, top = spacing.space14, end = pageEdge),
            )
        }
    }
}

/** The way to older days. While they load, a spinner stands in its place. */
@Composable
private fun EarlierButton(isLoading: Boolean, onClick: () -> Unit) {
    if (isLoading) {
        val label = stringResource(Res.string.planner_earlier_loading)
        Box(
            modifier = Modifier
                .size(CsuporkaTheme.layout.touchTarget)
                .semantics {
                    contentDescription = label
                    liveRegion = LiveRegionMode.Polite
                },
            contentAlignment = Alignment.Center,
        ) {
            LoadingRing(Modifier.size(SpinnerSize), tint = CsuporkaTheme.colors.onSurface)
        }
    } else {
        AppIconButton(CsuporkaIcons.history, stringResource(Res.string.planner_earlier_label), onClick)
    }
}

private val previewToday = LocalDate(2026, 12, 5)

private val previewPlan = Plan(
    today = previewToday,
    entries = listOf(
        5 to "Lencsefőzelék fasírttal",
        6 to "Rántott hal krumplipürével",
        7 to "Rántott hal krumplipürével",
        8 to "Paprikás csirke nokedlivel",
        10 to "Rakott krumpli",
    ).map { (day, name) ->
        val recipe = sampleRecipes.first { it.name == name }
        PlanEntry(
            id = PlanEntryId(Uuid.NIL),
            date = LocalDate(2026, 12, day),
            recipe = RecipeSummary(recipe.id, recipe.name, recipe.categories),
        )
    },
)

@Composable
private fun PlannerPreview(state: PlannerState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(760.dp)) {
            PlannerScreen(state, onAction = {}, onRecipeClick = {})
        }
    }
}

@Preview(name = "Planner, light")
@Composable
private fun WeekLightPreview() = PlannerPreview(PlannerState(previewPlan), darkTheme = false)

@Preview(name = "Planner, dark")
@Composable
private fun WeekDarkPreview() = PlannerPreview(PlannerState(previewPlan), darkTheme = true)

private val previewPast = PlannerState(
    plan = previewPlan,
    past = listOf(28 to "Gulyásleves", 29 to "Gulyásleves", 30 to "Spenótfőzelék tükörtojással").map { (day, name) ->
        val recipe = sampleRecipes.first { it.name == name }
        PlanEntry(PlanEntryId(Uuid.NIL), LocalDate(2026, 11, day), RecipeSummary(recipe.id, recipe.name, recipe.categories))
    },
    pastFrom = LocalDate(2026, 11, 28),
)

@Preview(name = "Planner, past days, light")
@Composable
private fun PastLightPreview() = PlannerPreview(previewPast, darkTheme = false)

@Preview(name = "Planner, past days, dark")
@Composable
private fun PastDarkPreview() = PlannerPreview(previewPast, darkTheme = true)

@Preview(name = "Planner, nothing planned, light")
@Composable
private fun EmptyLightPreview() =
    PlannerPreview(PlannerState(Plan(previewToday, emptyList())), darkTheme = false)

@Preview(name = "Planner, nothing planned, dark")
@Composable
private fun EmptyDarkPreview() =
    PlannerPreview(PlannerState(Plan(previewToday, emptyList())), darkTheme = true)

@Preview(name = "Planner, refresh failed, light")
@Composable
private fun RefreshFailedLightPreview() =
    PlannerPreview(PlannerState(previewPlan, error = DataError.NoConnection), darkTheme = false)

@Preview(name = "Planner, refresh failed, dark")
@Composable
private fun RefreshFailedDarkPreview() =
    PlannerPreview(PlannerState(previewPlan, error = DataError.NoConnection), darkTheme = true)

@Preview(name = "Planner, loading, light")
@Composable
private fun LoadingLightPreview() = PlannerPreview(PlannerState(), darkTheme = false)

@Preview(name = "Planner, loading, dark")
@Composable
private fun LoadingDarkPreview() = PlannerPreview(PlannerState(), darkTheme = true)

@Preview(name = "Planner, failed, light")
@Composable
private fun FailedLightPreview() = PlannerPreview(PlannerState(error = DataError.NoConnection), darkTheme = false)

@Preview(name = "Planner, failed, dark")
@Composable
private fun FailedDarkPreview() = PlannerPreview(PlannerState(error = DataError.Server), darkTheme = true)

@Preview(name = "Planner, loading past days, light")
@Composable
private fun LoadingPastLightPreview() =
    PlannerPreview(PlannerState(previewPlan, isLoadingPast = true), darkTheme = false)

@Preview(name = "Planner, past days failed, dark")
@Composable
private fun PastFailedDarkPreview() =
    PlannerPreview(PlannerState(previewPlan, hasPastFailed = true), darkTheme = true)
