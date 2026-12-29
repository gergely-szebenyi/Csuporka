package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSearchField
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonSize
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_new_title
import com.prekogdevs.csuporka.mobile.resources.recipes_count
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_add
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_body
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_title
import com.prekogdevs.csuporka.mobile.resources.recipes_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_loading
import com.prekogdevs.csuporka.mobile.resources.recipes_nothing_found
import com.prekogdevs.csuporka.mobile.resources.recipes_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import com.prekogdevs.csuporka.mobile.resources.recipes_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RecipeListRoot(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onRecipeClick: (RecipeId) -> Unit,
    viewModel: RecipeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs each time the screen appears, also when the user comes back to it.
    LaunchedEffect(viewModel) { viewModel.onAction(RecipeListAction.OnShow) }
    RecipeListScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onAddClick = onAddClick,
        onRecipeClick = onRecipeClick,
    )
}

/**
 * The household's recipe collection (Figma 4.1, 4.2). The [query] belongs to the screen: the
 * ViewModel only loads the list.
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
    val addButton: @Composable () -> Unit = {
        AppButton(
            text = stringResource(Res.string.recipe_form_new_title),
            onClick = onAddClick,
            variant = ButtonVariant.Honey,
            size = ButtonSize.Small,
            icon = CsuporkaIcons.plus,
        )
    }
    // The empty collection has its own, larger button.
    AppPage(topBar = { AppBackTopBar(onBackClick, action = addButton.takeUnless { state.recipes.isNullOrEmpty() }) }) {
        if (state.recipes == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                AppPageTitle(title = stringResource(Res.string.recipes_title))
                if (state.error == null) {
                    AppLoading(caption = stringResource(Res.string.recipes_loading))
                } else {
                    RecipeLoadFailed(
                        title = stringResource(Res.string.recipes_load_failed),
                        error = state.error,
                        onRetryClick = { onAction(RecipeListAction.OnRetryClick) },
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
    val contentInset = CsuporkaTheme.layout.contentInset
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
                subtitle = if (recipes.isEmpty()) null else stringResource(Res.string.recipes_count, recipes.size),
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
                        .padding(start = contentInset, top = spacing.space14, end = spacing.space16),
                    tone = NoteTone.Rust,
                )
            }
        }
        item(key = "search") {
            AppSearchField(
                state = query,
                placeholder = stringResource(Res.string.recipes_search),
                modifier = Modifier.padding(start = contentInset, top = spacing.space14, end = spacing.space16),
            )
        }
        if (found.isEmpty()) {
            item(key = "nothing found") {
                Text(
                    text = stringResource(Res.string.recipes_nothing_found),
                    modifier = Modifier
                        .padding(start = contentInset, top = spacing.space28, end = spacing.space16)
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
                onClick = { onRecipeClick(recipe.id) },
            )
        }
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
