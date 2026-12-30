package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBrandTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEndNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntryId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_earlier_title
import com.prekogdevs.csuporka.mobile.resources.planner_load_failed
import com.prekogdevs.csuporka.mobile.resources.planner_loading
import com.prekogdevs.csuporka.mobile.resources.planner_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.planner_title
import com.prekogdevs.csuporka.mobile.resources.planner_window_end
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** From this window height, divided by the text scale, the header stays above the days (D4). */
private val FixedHeaderFrom = 560.dp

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
    AppPage(topBar = { AppBrandTopBar() }) {
        if (state.plan == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                AppPageTitle(title = stringResource(Res.string.planner_title))
                if (state.error == null) {
                    AppLoading(caption = stringResource(Res.string.planner_loading))
                } else {
                    AppLoadFailed(
                        title = stringResource(Res.string.planner_load_failed),
                        error = state.error,
                        onRetryClick = { onAction(PlannerAction.OnRetryClick) },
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
    val isNewHousehold = days.none { it.recipe != null }
    // Changes only when another day becomes the first one, not with every scrolled pixel.
    val firstDay by remember(listState, today) { derivedStateOf { listState.firstDay(today) } }
    val header = @Composable {
        PlannerHeader(days.headerDays(firstDay, today), today, hasRefreshFailed = state.error != null)
    }
    val isHeaderFixed = LocalWindowInfo.current.containerDpSize.height / LocalDensity.current.fontScale >= FixedHeaderFrom
    Column(Modifier.fillMaxSize()) {
        if (isHeaderFixed) Box(Modifier.neverShrinks(hasRefreshFailed = state.error != null)) { header() }
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), state = listState) {
            if (!isHeaderFixed) item(key = "header") { header() }
            // The list keeps its first item in place, so older days appear right below this one.
            item(key = "earlier") {
                EarlierHint(state.isLoadingPast, state.hasPastFailed, onEarlierClick)
            }
            // The date as a string, because Android can save only simple keys.
            items(days, key = { it.date.toString() }) { day ->
                Column {
                    weekBreaks[day.date]?.let { WeekBreak(day.date, it) }
                    if (day.date == today) {
                        TodayRow(day, onRecipeClick = { onRecipeClick(it.id) })
                    } else {
                        DayRow(day, isNewHousehold, onRecipeClick = { onRecipeClick(it.id) })
                    }
                }
            }
            item(key = "window end") {
                AppEndNote(
                    text = stringResource(Res.string.planner_window_end),
                    modifier = Modifier.padding(bottom = CsuporkaTheme.spacing.space24),
                )
            }
        }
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
 * Keeps the header as high as it has been in this window. The two titles differ in height, and a
 * header that gets lower moves the end of the list, which decides the title: at the end of the list
 * the two titles would replace each other forever.
 */
@Composable
private fun Modifier.neverShrinks(hasRefreshFailed: Boolean): Modifier {
    val window = LocalWindowInfo.current.containerDpSize
    val highest = remember(window, LocalDensity.current, hasRefreshFailed) { HeaderHeight() }
    return layout { measurable, constraints ->
        val header = measurable.measure(constraints)
        highest.px = maxOf(highest.px, header.height)
        layout(header.width, highest.px) { header.place(0, 0) }
    }
}

/** Not a state: only the layout that writes it reads it. */
private class HeaderHeight(var px: Int = 0)

/** The title and the variety of the seven [days] on the screen, which start today or on a past day. */
@Composable
private fun PlannerHeader(days: List<PlannerDay>, today: LocalDate, hasRefreshFailed: Boolean) {
    val spacing = CsuporkaTheme.spacing
    val contentInset = CsuporkaTheme.layout.contentInset
    val variety = remember(days) { days.variety() }
    Column {
        if (days.first().isPast) {
            AppPageTitle(
                title = stringResource(Res.string.planner_earlier_title),
                size = PageTitleSize.Title,
                date = dateRange(days.first().date, days.last().date),
            )
        } else {
            AppPageTitle(title = stringResource(Res.string.planner_title), date = fullDate(today))
        }
        if (hasRefreshFailed) {
            AppNote(
                text = stringResource(Res.string.planner_refresh_failed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentInset, top = spacing.space14, end = spacing.space16),
                tone = NoteTone.Rust,
            )
        }
        VarietyBlock(
            variety = variety,
            modifier = Modifier
                .fillMaxWidth()
                // The space below keeps the scrolled days off the chips.
                .padding(start = contentInset, top = spacing.space16, end = spacing.space20, bottom = spacing.space8),
        )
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
