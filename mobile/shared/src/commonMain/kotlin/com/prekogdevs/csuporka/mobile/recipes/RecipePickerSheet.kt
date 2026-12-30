package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppMarginLine
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPaperBackground
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSearchField
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheet
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSheetHeader
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.areSheetsCards
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_picker_title
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_body
import com.prekogdevs.csuporka.mobile.resources.recipes_empty_title
import com.prekogdevs.csuporka.mobile.resources.recipes_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_loading
import com.prekogdevs.csuporka.mobile.resources.recipes_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The sheet that asks what to cook on the day [date] (Figma 3.1). A tap on a recipe calls
 * [onChoose]; the caller closes the sheet. It loads the recipes each time it opens.
 */
@Composable
internal fun RecipePickerSheet(
    date: String,
    onChoose: (RecipeSummary) -> Unit,
    onDismiss: () -> Unit,
    viewModel: RecipeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.onAction(RecipeListAction.OnShow) }
    // Remembered outside the sheet, so that the text stays when the sheet turns into a card.
    val query = rememberTextFieldState()
    AppSheet(onDismissRequest = onDismiss) {
        RecipePickerContent(
            state = state,
            date = date,
            onRetryClick = { viewModel.onAction(RecipeListAction.OnRetryClick) },
            onChoose = onChoose,
            query = query,
        )
    }
}

/**
 * What is on the sheet. A bottom sheet is always full height; [isCard] makes the content as high as
 * its list.
 */
@Composable
internal fun RecipePickerContent(
    state: RecipeListState,
    date: String,
    onRetryClick: () -> Unit,
    onChoose: (RecipeSummary) -> Unit,
    query: TextFieldState = rememberTextFieldState(),
    isCard: Boolean = areSheetsCards(),
) {
    val spacing = CsuporkaTheme.spacing
    Column(
        // On a card the keyboard's height is already used up, and this adds nothing.
        if (isCard) Modifier.imePadding().padding(bottom = spacing.space22) else Modifier.fillMaxHeight().imePadding(),
    ) {
        AppSheetHeader(title = stringResource(Res.string.recipe_picker_title), date = date)
        if (!state.recipes.isNullOrEmpty()) {
            AppSearchField(
                state = query,
                placeholder = stringResource(Res.string.recipes_search),
                modifier = Modifier.padding(start = spacing.space22, top = spacing.space12, end = spacing.space22),
            )
        }
        Box(Modifier.weight(1f, fill = !isCard).fillMaxWidth().keepTallest()) {
            Box(Modifier.matchParentSize()) {
                AppMarginLine(Modifier.padding(start = CsuporkaTheme.layout.marginLine))
            }
            if (state.recipes.isNullOrEmpty()) {
                PickerWithoutRecipes(state, onRetryClick)
            } else {
                PickerRecipes(state.recipes, hasRefreshFailed = state.error != null, query, onChoose)
            }
        }
    }
}

@Composable
private fun PickerWithoutRecipes(state: RecipeListState, onRetryClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        when {
            state.recipes != null -> AppEmptyState(
                illustration = CsuporkaIcons.Illustration.pot,
                title = stringResource(Res.string.recipes_empty_title),
                body = stringResource(Res.string.recipes_empty_body),
            )
            state.error != null -> AppLoadFailed(
                title = stringResource(Res.string.recipes_load_failed),
                error = state.error,
                onRetryClick = onRetryClick,
            )
            else -> AppLoading(caption = stringResource(Res.string.recipes_loading))
        }
    }
}

@Composable
private fun PickerRecipes(
    recipes: List<RecipeSummary>,
    hasRefreshFailed: Boolean,
    query: TextFieldState,
    onChoose: (RecipeSummary) -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val found = remember(recipes, query.text) { searchRecipes(recipes, query.text.toString()) }
    LazyColumn(Modifier.fillMaxWidth().padding(top = spacing.space6)) {
        if (hasRefreshFailed) {
            item(key = "refresh failed") {
                AppNote(
                    text = stringResource(Res.string.recipes_refresh_failed),
                    modifier = Modifier.fillMaxWidth().padding(
                        start = CsuporkaTheme.layout.contentInset,
                        top = spacing.space8,
                        end = spacing.space16,
                    ),
                    tone = NoteTone.Rust,
                )
            }
        }
        recipeRows(found, onRecipeClick = onChoose)
    }
}

/** Never gets lower than it has been, so that a card stays in place while a search shortens its list. */
@Composable
private fun Modifier.keepTallest(): Modifier {
    // Not a state: only the next measuring reads it.
    val tallest = remember { intArrayOf(0) }
    return layout { measurable, constraints ->
        val minHeight = tallest[0].coerceIn(constraints.minHeight, constraints.maxHeight)
        val placeable = measurable.measure(constraints.copy(minHeight = minHeight))
        tallest[0] = maxOf(tallest[0], placeable.height)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
}

@Composable
private fun PickerPreview(state: RecipeListState, darkTheme: Boolean, query: String = "") {
    CsuporkaPreview(darkTheme = darkTheme) {
        AppPaperBackground(Modifier.width(393.dp).height(780.dp)) {
            RecipePickerContent(
                state = state,
                date = "Szerda, december 9.",
                onRetryClick = {},
                onChoose = {},
                query = TextFieldState(query),
                isCard = false,
            )
        }
    }
}

private val previewState = RecipeListState(sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) })

@Preview(name = "Recipe picker, light")
@Composable
private fun PickerLightPreview() = PickerPreview(previewState, darkTheme = false)

@Preview(name = "Recipe picker, dark")
@Composable
private fun PickerDarkPreview() = PickerPreview(previewState, darkTheme = true)

@Preview(name = "Recipe picker, nothing found, light")
@Composable
private fun PickerNothingFoundLightPreview() = PickerPreview(previewState, darkTheme = false, query = "pizza")

@Preview(name = "Recipe picker, nothing found, dark")
@Composable
private fun PickerNothingFoundDarkPreview() = PickerPreview(previewState, darkTheme = true, query = "pizza")

@Preview(name = "Recipe picker, failed, light")
@Composable
private fun PickerFailedLightPreview() =
    PickerPreview(RecipeListState(error = DataError.NoConnection), darkTheme = false)

@Preview(name = "Recipe picker, failed, dark")
@Composable
private fun PickerFailedDarkPreview() =
    PickerPreview(RecipeListState(error = DataError.NoConnection), darkTheme = true)
