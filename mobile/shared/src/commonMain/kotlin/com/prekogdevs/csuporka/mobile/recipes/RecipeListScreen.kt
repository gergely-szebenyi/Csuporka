package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSearchField
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_new_title
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_add
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_body
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_title
import com.prekogdevs.csuporka.mobile.resources.recipes_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_loading
import com.prekogdevs.csuporka.mobile.resources.recipes_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import com.prekogdevs.csuporka.mobile.resources.recipes_search_close
import com.prekogdevs.csuporka.mobile.resources.recipes_search_open
import com.prekogdevs.csuporka.mobile.resources.recipes_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RecipeListRoot(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
    deletions: Int = 0,
    viewModel: RecipeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs each time the screen appears, also when the user comes back to it, and after each
    // of the [deletions] of recipes beside it.
    LaunchedEffect(viewModel, deletions) { viewModel.onAction(RecipeListAction.OnShow) }
    RecipeListScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onAddClick = onAddClick,
        onRecipeClick = onRecipeClick,
    )
}

/**
 * The household's recipe collection (Figma 4.1, 4.2). The search with its [query] belongs to the
 * screen: the ViewModel only loads the list. It opens in the top bar, so it stays above the list.
 */
@Composable
internal fun RecipeListScreen(
    state: RecipeListState,
    onAction: (RecipeListAction) -> Unit,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
    query: TextFieldState = rememberTextFieldState(),
) {
    // Remembered here, so that the list keeps its place while another state is shown.
    val listState = rememberLazyListState()
    val pageEdge = CsuporkaTheme.layout.pageEdge
    var isSearchOpen by rememberSaveable { mutableStateOf(query.text.isNotEmpty()) }
    // Only a tap brings the cursor: coming back from a recipe must not open the keyboard.
    var isCursorAwaited by remember { mutableStateOf(false) }
    val closeSearch = {
        query.clearText()
        isSearchOpen = false
    }
    val isEmpty = state.recipes?.isEmpty() == true
    LaunchedEffect(isEmpty) { if (isEmpty) closeSearch() }

    val searchField: @Composable () -> Unit = {
        val focus = remember { FocusRequester() }
        AppSearchField(
            state = query,
            placeholder = stringResource(Res.string.recipes_search),
            modifier = Modifier.focusRequester(focus),
        )
        if (isCursorAwaited) {
            LaunchedEffect(Unit) {
                focus.requestFocus()
                isCursorAwaited = false
            }
        }
    }
    val actions: @Composable () -> Unit = {
        if (isSearchOpen) {
            AppIconButton(CsuporkaIcons.close, stringResource(Res.string.recipes_search_close), closeSearch)
        } else {
            Row {
                AppIconButton(
                    icon = CsuporkaIcons.search,
                    contentDescription = stringResource(Res.string.recipes_search_open),
                    onClick = {
                        isSearchOpen = true
                        isCursorAwaited = true
                    },
                )
                AppIconButton(CsuporkaIcons.plus, stringResource(Res.string.recipe_form_new_title), onAddClick)
            }
        }
    }
    // The empty collection has its own, larger button.
    val hasRecipes = !state.recipes.isNullOrEmpty()
    AppPage(
        topBar = {
            AppBackTopBar(
                onBackClick = onBackClick,
                middle = searchField.takeIf { hasRecipes && isSearchOpen },
                action = actions.takeIf { hasRecipes },
            )
        },
    ) {
        if (state.recipes == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                AppPageTitle(title = stringResource(Res.string.recipes_title), startInset = pageEdge)
                if (state.error == null) {
                    AppLoading(caption = stringResource(Res.string.recipes_loading), startInset = pageEdge)
                } else {
                    AppLoadFailed(
                        title = stringResource(Res.string.recipes_load_failed),
                        error = state.error,
                        onRetryClick = { onAction(RecipeListAction.OnRetryClick) },
                        startInset = pageEdge,
                    )
                }
            }
        } else {
            AppPullToRefresh(
                isRefreshing = state.isRefreshing,
                onRefresh = { onAction(RecipeListAction.OnRefresh) },
            ) {
                RecipeList(
                    recipes = state.recipes,
                    hasRefreshFailed = state.error != null,
                    query = query,
                    listState = listState,
                    onAddClick = onAddClick,
                    onRecipeClick = onRecipeClick,
                )
            }
        }
    }
}

@Composable
private fun RecipeList(
    recipes: List<RecipeSummary>,
    hasRefreshFailed: Boolean,
    query: TextFieldState,
    listState: LazyListState,
    onAddClick: () -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val pageEdge = CsuporkaTheme.layout.pageEdge
    val found = remember(recipes, query.text) { searchRecipes(recipes, query.text.toString()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        // The keyboard covers the end of the list; this lets the user scroll it into view.
        contentPadding = WindowInsets.ime.asPaddingValues(),
    ) {
        item(key = "title") {
            AppPageTitle(
                title = stringResource(Res.string.recipes_title),
                modifier = Modifier.padding(bottom = spacing.space10),
                startInset = pageEdge,
            )
        }
        if (recipes.isEmpty()) {
            item(key = "empty") {
                AppEmptyState(
                    illustration = CsuporkaIcons.Illustration.pot,
                    title = stringResource(Res.string.recipes_empty_title),
                    body = stringResource(Res.string.recipes_empty_body),
                    actionText = stringResource(Res.string.recipes_empty_add),
                    actionIcon = CsuporkaIcons.plus,
                    onActionClick = onAddClick,
                    startInset = pageEdge,
                )
            }
            return@LazyColumn
        }
        if (hasRefreshFailed) {
            item(key = "refresh failed") {
                AppNote(
                    text = stringResource(Res.string.recipes_refresh_failed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = pageEdge, top = spacing.space4, end = pageEdge, bottom = spacing.space10),
                    tone = NoteTone.Rust,
                )
            }
        }
        recipeRows(found, inset = pageEdge, onRecipeClick = { onRecipeClick(it.id) })
    }
}

@Composable
private fun RecipeListPreview(state: RecipeListState, darkTheme: Boolean, query: String = "") {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(700.dp)) {
            RecipeListScreen(
                state = state,
                onAction = {},
                onBackClick = {},
                onAddClick = {},
                onRecipeClick = {},
                query = TextFieldState(query),
            )
        }
    }
}

private val previewRecipes = sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) }

@Preview(name = "Recipes, light")
@Composable
private fun ListLightPreview() = RecipeListPreview(RecipeListState(previewRecipes), darkTheme = false)

@Preview(name = "Recipes, dark")
@Composable
private fun ListDarkPreview() = RecipeListPreview(RecipeListState(previewRecipes), darkTheme = true)

@Preview(name = "Recipes, refresh failed, light")
@Composable
private fun RefreshFailedLightPreview() =
    RecipeListPreview(RecipeListState(previewRecipes, error = DataError.NoConnection), darkTheme = false)

@Preview(name = "Recipes, refresh failed, dark")
@Composable
private fun RefreshFailedDarkPreview() =
    RecipeListPreview(RecipeListState(previewRecipes, error = DataError.NoConnection), darkTheme = true)

@Preview(name = "Recipes, nothing found, light")
@Composable
private fun NothingFoundLightPreview() =
    RecipeListPreview(RecipeListState(previewRecipes), darkTheme = false, query = "pizza")

@Preview(name = "Recipes, nothing found, dark")
@Composable
private fun NothingFoundDarkPreview() =
    RecipeListPreview(RecipeListState(previewRecipes), darkTheme = true, query = "pizza")

@Preview(name = "Recipes, empty, light")
@Composable
private fun EmptyLightPreview() = RecipeListPreview(RecipeListState(emptyList()), darkTheme = false)

@Preview(name = "Recipes, empty, dark")
@Composable
private fun EmptyDarkPreview() = RecipeListPreview(RecipeListState(emptyList()), darkTheme = true)

@Preview(name = "Recipes, loading, light")
@Composable
private fun LoadingLightPreview() = RecipeListPreview(RecipeListState(), darkTheme = false)

@Preview(name = "Recipes, loading, dark")
@Composable
private fun LoadingDarkPreview() = RecipeListPreview(RecipeListState(), darkTheme = true)

@Preview(name = "Recipes, failed, light")
@Composable
private fun FailedLightPreview() =
    RecipeListPreview(RecipeListState(error = DataError.NoConnection), darkTheme = false)

@Preview(name = "Recipes, failed, dark")
@Composable
private fun FailedDarkPreview() = RecipeListPreview(RecipeListState(error = DataError.Server), darkTheme = true)
