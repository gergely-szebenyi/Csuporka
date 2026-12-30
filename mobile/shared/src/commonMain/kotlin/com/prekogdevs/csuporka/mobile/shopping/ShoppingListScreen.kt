package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLinkEntry
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPullToRefresh
import com.prekogdevs.csuporka.mobile.designsystem.component.AppShoppingItem
import com.prekogdevs.csuporka.mobile.designsystem.component.AppToastHost
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingRecipe
import com.prekogdevs.csuporka.mobile.recipes.findLinks
import com.prekogdevs.csuporka.mobile.recipes.openInBrowser
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import com.prekogdevs.csuporka.mobile.recipes.takeLinksApart
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.shopping_by_recipe
import com.prekogdevs.csuporka.mobile.resources.shopping_check_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_checked
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_action
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_body
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_title
import com.prekogdevs.csuporka.mobile.resources.shopping_load_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_loading
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_new
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_remove_checked
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_remove_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_no_ingredients
import com.prekogdevs.csuporka.mobile.resources.shopping_recipe_link
import com.prekogdevs.csuporka.mobile.resources.shopping_recipe_progress
import com.prekogdevs.csuporka.mobile.resources.shopping_refresh_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_title
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.collectLatest
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** From this page width, divided by the text scale, the list has two columns. */
private val TwoColumnsFrom = 560.dp

/** Figma 5.1 on a tablet: 276 of the 600 wide page. */
private const val FIRST_COLUMN_SHARE = 0.46f

/** The list beside the planner (Figma 2.1 on a tablet). New items are added on the list's own tab. */
@Composable
internal fun ShoppingListPane() = ShoppingListRoot(onOpenPlanner = {}, isPane = true)

@Composable
internal fun ShoppingListRoot(
    onOpenPlanner: () -> Unit,
    isPane: Boolean = false,
    viewModel: ShoppingListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val toasts = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // The newest failure replaces the toast of the one before.
            viewModel.events.collectLatest { event ->
                val text = when (event) {
                    ShoppingListEvent.CheckFailed -> Res.string.shopping_check_failed
                    ShoppingListEvent.RemoveFailed -> Res.string.shopping_manual_remove_failed
                }
                toasts.showSnackbar(getString(text))
            }
        }
    }
    // Runs each time the screen appears, also when the user comes back to it.
    LaunchedEffect(viewModel) { viewModel.onAction(ShoppingListAction.OnShow) }
    ShoppingListScreen(state, viewModel::onAction, onOpenPlanner, toasts, isPane)
}

/**
 * The household's shopping list (Figma 5.1-5.3): what is left to buy, with the same ingredient of
 * several recipes in one row, then what is checked and the planned recipes, both folded. As a pane it
 * has no button for a new item.
 */
@Composable
internal fun ShoppingListScreen(
    state: ShoppingListState,
    onAction: (ShoppingListAction) -> Unit,
    onOpenPlanner: () -> Unit,
    toasts: SnackbarHostState = remember { SnackbarHostState() },
    isPane: Boolean = false,
) {
    // Remembered here, so that the list keeps its place while another state is shown.
    val listState = rememberLazyListState()
    val folds = rememberShoppingFolds()
    val pageEdge = CsuporkaTheme.layout.pageEdge
    val addButton: @Composable () -> Unit = {
        AppIconButton(
            icon = CsuporkaIcons.plus,
            contentDescription = stringResource(Res.string.shopping_manual_new),
            onClick = { onAction(ShoppingListAction.OnAddClick) },
        )
    }
    Box(Modifier.fillMaxSize()) {
        AppPage {
            if (state.list == null) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    AppPageTitle(title = stringResource(Res.string.shopping_title), startInset = pageEdge)
                    if (state.error == null) {
                        AppLoading(caption = stringResource(Res.string.shopping_loading), startInset = pageEdge)
                    } else {
                        AppLoadFailed(
                            title = stringResource(Res.string.shopping_load_failed),
                            error = state.error,
                            onRetryClick = { onAction(ShoppingListAction.OnRetryClick) },
                            startInset = pageEdge,
                        )
                    }
                }
            } else {
                AppPullToRefresh(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onAction(ShoppingListAction.OnRefresh) },
                ) {
                    Items(
                        list = state.list,
                        hasRefreshFailed = state.error != null,
                        isRemoving = state.isRemoving,
                        listState = listState,
                        folds = folds,
                        onAction = onAction,
                        onOpenPlanner = onOpenPlanner,
                        titleAction = addButton.takeUnless { isPane },
                    )
                }
            }
        }
        AppToastHost(
            hostState = toasts,
            modifier = Modifier.align(Alignment.BottomCenter),
            bottomOffset = CsuporkaTheme.spacing.space12,
        )
    }
    if (state.isAddSheetOpen) {
        NewItemSheet(
            isAdding = state.isAdding,
            error = state.addError,
            onDismiss = { onAction(ShoppingListAction.OnAddDismiss) },
            onAdd = { onAction(ShoppingListAction.OnAddConfirm(it)) },
        )
    }
}

@Composable
private fun Items(
    list: ShoppingList,
    hasRefreshFailed: Boolean,
    isRemoving: Boolean,
    listState: LazyListState,
    folds: ShoppingFolds,
    onAction: (ShoppingListAction) -> Unit,
    onOpenPlanner: () -> Unit,
    titleAction: (@Composable () -> Unit)?,
) {
    val spacing = CsuporkaTheme.spacing
    val pageEdge = CsuporkaTheme.layout.pageEdge
    val merged = remember(list) { list.merge() }
    val toBuyAndChecked = mergedRows(merged, folds, isRemoving, onAction)
    val byRecipe = byRecipeRows(merged.recipes, folds, onAction)
    BoxWithConstraints {
        val hasTwoColumns = maxWidth / LocalDensity.current.fontScale >= TwoColumnsFrom
        LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
            item(key = "title") {
                Row(verticalAlignment = Alignment.Bottom) {
                    AppPageTitle(
                        title = stringResource(Res.string.shopping_title),
                        modifier = Modifier.weight(1f),
                        startInset = pageEdge,
                    )
                    if (titleAction != null) Box(Modifier.padding(end = spacing.space16)) { titleAction() }
                }
            }
            if (hasRefreshFailed) {
                item(key = "refresh failed") {
                    AppNote(
                        text = stringResource(Res.string.shopping_refresh_failed),
                        modifier = Modifier.fillMaxWidth().padding(start = pageEdge, top = spacing.space14, end = pageEdge),
                        tone = NoteTone.Rust,
                    )
                }
            }
            if (merged.isEmpty) {
                item(key = "empty") {
                    AppEmptyState(
                        illustration = CsuporkaIcons.Illustration.basket,
                        title = stringResource(Res.string.shopping_empty_title),
                        body = stringResource(Res.string.shopping_empty_body),
                        actionText = stringResource(Res.string.shopping_empty_action),
                        actionVariant = ButtonVariant.Primary,
                        onActionClick = onOpenPlanner,
                        startInset = pageEdge,
                    )
                }
            }
            if (hasTwoColumns) {
                item(key = "columns") { TwoColumns(toBuyAndChecked, byRecipe) }
            } else {
                items(toBuyAndChecked + byRecipe, key = { it.key }) { it.content() }
            }
            item(key = "end") { Box(Modifier.height(spacing.space24)) }
        }
    }
}

/** What to buy beside the recipes (Figma 5.1 on a tablet). The rows keep the page's edges, also between the columns. */
@Composable
private fun TwoColumns(first: List<ListRow>, second: List<ListRow>) {
    Row(Modifier.fillMaxWidth()) {
        listOf(first to FIRST_COLUMN_SHARE, second to 1 - FIRST_COLUMN_SHARE).forEach { (rows, share) ->
            Column(Modifier.weight(share)) {
                rows.forEach { row -> key(row.key) { row.content() } }
            }
        }
    }
}

/** A row of the list; its [key] is unique in the whole list. */
private class ListRow(val key: String, val content: @Composable () -> Unit)

/** What is left to buy, and below it the part "Kipipálva". */
private fun mergedRows(
    list: MergedShoppingList,
    folds: ShoppingFolds,
    isRemoving: Boolean,
    onAction: (ShoppingListAction) -> Unit,
): List<ListRow> = buildList {
    if (list.toBuy.isNotEmpty()) {
        add(ListRow("to buy") { Spacer(Modifier.height(CsuporkaTheme.spacing.space8)) })
        list.toBuy.forEach { row -> add(ListRow("to buy ${row.key}") { Item(row, checked = false, onAction) }) }
    }
    if (list.checked.isEmpty()) return@buildList
    val isOpen = folds.isCheckedOpen ?: list.toBuy.isEmpty()
    add(
        ListRow("checked") {
            FoldRow(
                title = stringResource(Res.string.shopping_checked),
                value = list.checked.size.toString(),
                isOpen = isOpen,
                onClick = { folds.isCheckedOpen = !isOpen },
                modifier = Modifier.padding(top = CsuporkaTheme.spacing.space8),
            )
        },
    )
    if (!isOpen) return@buildList
    list.checked.forEach { row -> add(ListRow("checked ${row.key}") { Item(row, checked = true, onAction) }) }
    if (list.hasCheckedManualItem) {
        add(
            ListRow("remove checked") {
                AppButton(
                    text = stringResource(Res.string.shopping_manual_remove_checked),
                    onClick = { onAction(ShoppingListAction.OnRemoveCheckedClick) },
                    // With the button's own padding, its icon stands on the page's edge.
                    modifier = Modifier.padding(horizontal = CsuporkaTheme.spacing.space16, vertical = CsuporkaTheme.spacing.space8),
                    variant = ButtonVariant.TextDanger,
                    enabled = !isRemoving,
                    icon = CsuporkaIcons.trash,
                )
            },
        )
    }
}

@Composable
private fun Item(row: ShoppingRow, checked: Boolean, onAction: (ShoppingListAction) -> Unit) {
    AppShoppingItem(
        name = row.name,
        checked = checked,
        onCheckedChange = { onAction(ShoppingListAction.OnCheckedChange(row.ids, it)) },
        quantity = row.ingredients.map { quantity(it) }.joinToString(" + ").ifEmpty { null },
    )
}

@Composable
private fun quantity(ingredient: IngredientLine) = "${ingredient.quantity} ${stringResource(ingredient.unit.label)}"

/** The part "Receptek szerint": each recipe folded, or open with its own ingredients. */
private fun byRecipeRows(
    recipes: List<RecipeOnList>,
    folds: ShoppingFolds,
    onAction: (ShoppingListAction) -> Unit,
): List<ListRow> = buildList {
    if (recipes.isEmpty()) return@buildList
    add(
        ListRow("recipes") {
            Text(
                text = stringResource(Res.string.shopping_by_recipe),
                modifier = Modifier
                    .padding(horizontal = CsuporkaTheme.layout.pageEdge)
                    .padding(top = CsuporkaTheme.spacing.space24)
                    .semantics { heading() },
                style = CsuporkaTheme.typography.displaySection,
                color = CsuporkaTheme.colors.onSurface,
            )
        },
    )
    recipes.forEach { onList ->
        val key = onList.recipe.id.value.toString()
        val isOpen = key in folds.openRecipes
        add(
            ListRow("recipe $key") {
                FoldRow(
                    title = onList.recipe.name,
                    value = recipeValue(onList),
                    isOpen = isOpen,
                    onClick = { folds.openRecipes = if (isOpen) folds.openRecipes - key else folds.openRecipes + key },
                )
            },
        )
        if (!isOpen) return@forEach
        if (onList.items.isEmpty()) add(ListRow("description $key") { RecipeWithoutIngredients(onList.recipe) })
        onList.items.forEach { item ->
            add(
                ListRow("item ${item.id.value}") {
                    AppShoppingItem(
                        name = item.ingredient.name,
                        checked = item.checked,
                        onCheckedChange = { onAction(ShoppingListAction.OnCheckedChange(listOf(item.id), it)) },
                        quantity = quantity(item.ingredient),
                    )
                },
            )
        }
    }
}

/** How much of the recipe is bought, or that it has a link instead of ingredients. */
@Composable
private fun recipeValue(onList: RecipeOnList): String? {
    val hasLink = remember(onList.recipe.description) { findLinks(onList.recipe.description).isNotEmpty() }
    return when {
        onList.items.isNotEmpty() ->
            stringResource(Res.string.shopping_recipe_progress, onList.checkedCount, onList.items.size)
        hasLink -> stringResource(Res.string.shopping_recipe_link)
        else -> null
    }
}

/**
 * The parts of the list that the user opened or folded.
 *
 * @property isCheckedOpen what the user chose for "Kipipálva"; `null` until then.
 * @property openRecipes the IDs of the open recipes, as text, because Android can save only simple values.
 */
private class ShoppingFolds(checkedOpen: MutableState<Boolean?>, openRecipes: MutableState<List<String>>) {
    var isCheckedOpen by checkedOpen
    var openRecipes by openRecipes
}

/** Kept while the user is on another tab or turns the phone. */
@Composable
private fun rememberShoppingFolds(): ShoppingFolds {
    val isCheckedOpen = rememberSaveable { mutableStateOf<Boolean?>(null) }
    val openRecipes = rememberSaveable { mutableStateOf(emptyList<String>()) }
    return remember(isCheckedOpen, openRecipes) { ShoppingFolds(isCheckedOpen, openRecipes) }
}

@Composable
private fun RecipeWithoutIngredients(recipe: ShoppingRecipe) {
    val uriHandler = LocalUriHandler.current
    val description = remember(recipe.description) { takeLinksApart(recipe.description) }
    val text = listOf(stringResource(Res.string.shopping_no_ingredients), description.text)
        .filter { it.isNotEmpty() }
        .joinToString(" ")
    Column {
        if (description.links.isEmpty()) {
            Text(
                text = text,
                modifier = Modifier.padding(
                    start = CsuporkaTheme.layout.pageEdge,
                    top = CsuporkaTheme.spacing.space8,
                    end = CsuporkaTheme.layout.pageEdge,
                    bottom = CsuporkaTheme.spacing.space8,
                ),
                style = CsuporkaTheme.typography.bodySmall,
                color = CsuporkaTheme.colors.onSurfaceVariant,
            )
        }
        description.links.forEachIndexed { index, link ->
            AppLinkEntry(
                description = text.takeIf { index == 0 },
                url = link.label,
                onClick = { uriHandler.openInBrowser(link.url) },
            )
        }
    }
}

private val previewList: ShoppingList = run {
    val planned = listOf(
        "Lencsefőzelék fasírttal" to listOf(5),
        "Rántott hal krumplipürével" to listOf(6, 7),
        "Paprikás csirke nokedlivel" to listOf(8),
    ).map { (name, days) -> sampleRecipes.first { it.name == name } to days.map { LocalDate(2026, 12, it) } }
    ShoppingList(
        from = LocalDate(2026, 12, 5),
        to = LocalDate(2026, 12, 11),
        recipes = planned.map { (recipe, days) -> ShoppingRecipe(recipe.id, recipe.name, recipe.description, days) },
        items = planned.flatMap { (recipe, _) ->
            recipe.ingredients.mapIndexed { index, line ->
                ShoppingItem.FromRecipe(ShoppingItemId(Uuid.random()), checked = index % 2 == 0, recipe.id, line)
            }
        } + ShoppingItem.Manual(ShoppingItemId(Uuid.random()), checked = true, text = "2 csomag WC-papír"),
    )
}

@Composable
private fun ShoppingListPreview(state: ShoppingListState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(760.dp)) {
            ShoppingListScreen(state, onAction = {}, onOpenPlanner = {})
        }
    }
}

@Preview(name = "Shopping list, light")
@Composable
private fun ListLightPreview() = ShoppingListPreview(ShoppingListState(previewList), darkTheme = false)

@Preview(name = "Shopping list, dark")
@Composable
private fun ListDarkPreview() = ShoppingListPreview(ShoppingListState(previewList), darkTheme = true)

@Preview(name = "Shopping list, empty, light")
@Composable
private fun EmptyLightPreview() = ShoppingListPreview(
    ShoppingListState(previewList.copy(recipes = emptyList(), items = emptyList())),
    darkTheme = false,
)

@Preview(name = "Shopping list, empty, dark")
@Composable
private fun EmptyDarkPreview() = ShoppingListPreview(
    ShoppingListState(previewList.copy(recipes = emptyList(), items = emptyList())),
    darkTheme = true,
)

@Preview(name = "Shopping list, loading, light")
@Composable
private fun LoadingLightPreview() = ShoppingListPreview(ShoppingListState(), darkTheme = false)

@Preview(name = "Shopping list, failed, dark")
@Composable
private fun FailedDarkPreview() =
    ShoppingListPreview(ShoppingListState(error = DataError.NoConnection), darkTheme = true)
