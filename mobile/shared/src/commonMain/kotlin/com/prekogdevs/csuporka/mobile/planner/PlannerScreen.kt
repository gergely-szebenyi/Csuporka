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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntryId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_load_failed
import com.prekogdevs.csuporka.mobile.resources.planner_loading
import com.prekogdevs.csuporka.mobile.resources.planner_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.planner_title
import com.prekogdevs.csuporka.mobile.resources.planner_window_end
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PlannerRoot(onRecipeClick: (RecipeId) -> Unit, viewModel: PlannerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs each time the screen appears, also when the user comes back to it.
    LaunchedEffect(viewModel) { viewModel.onAction(PlannerAction.OnShow) }
    PlannerScreen(state, viewModel::onAction, onRecipeClick)
}

/**
 * The household's plan from today to six days later (Figma 2.1, 2.3). Today is the one in the plan,
 * so before the first plan the title has no date.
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
                Week(state.plan, hasRefreshFailed = state.error != null, listState, onRecipeClick)
            }
        }
    }
}

@Composable
private fun Week(
    plan: Plan,
    hasRefreshFailed: Boolean,
    listState: LazyListState,
    onRecipeClick: (RecipeId) -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val contentInset = CsuporkaTheme.layout.contentInset
    val days = remember(plan) { plan.plannerDays() }
    val variety = remember(days) { days.variety() }
    val nextWeekStart = remember(days) { days.nextWeekStart() }
    val isNewHousehold = days.none { it.recipe != null }
    LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
        item(key = "title") {
            AppPageTitle(title = stringResource(Res.string.planner_title), date = fullDate(plan.today))
        }
        if (hasRefreshFailed) {
            item(key = "refresh failed") {
                AppNote(
                    text = stringResource(Res.string.planner_refresh_failed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = contentInset, top = spacing.space14, end = spacing.space16),
                    tone = NoteTone.Rust,
                )
            }
        }
        item(key = "variety") {
            VarietyBlock(
                variety = variety,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentInset, top = spacing.space16, end = spacing.space20, bottom = spacing.space16),
            )
        }
        // The date as a string, because Android can save only simple keys.
        itemsIndexed(days, key = { _, day -> day.date.toString() }) { index, day ->
            Column {
                if (day.date == nextWeekStart) WeekBreak(day.date)
                if (index == 0) {
                    TodayRow(day, onRecipeClick = { onRecipeClick(it.id) })
                } else {
                    DayRow(day, isNewHousehold, onRecipeClick = { onRecipeClick(it.id) })
                }
            }
        }
        item(key = "window end") {
            AppEndNote(
                text = stringResource(Res.string.planner_window_end),
                modifier = Modifier.padding(bottom = spacing.space24),
            )
        }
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
