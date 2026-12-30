package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppGroupHeader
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
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingRecipe
import com.prekogdevs.csuporka.mobile.planner.dateRange
import com.prekogdevs.csuporka.mobile.recipes.openInBrowser
import com.prekogdevs.csuporka.mobile.recipes.parseDescription
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.shopping_check_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_dates
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_action
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_body
import com.prekogdevs.csuporka.mobile.resources.shopping_empty_title
import com.prekogdevs.csuporka.mobile.resources.shopping_load_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_loading
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_new
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_remove_checked
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_remove_failed
import com.prekogdevs.csuporka.mobile.resources.shopping_manual_title
import com.prekogdevs.csuporka.mobile.resources.shopping_no_ingredients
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
 * The household's shopping list (Figma 5.1-5.3): the manual items, then each planned recipe with
 * its ingredients, or with its description and links when it has none. As a pane it has no button for a new item.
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
                    AppPageTitle(title = stringResource(Res.string.shopping_title))
                    if (state.error == null) {
                        AppLoading(caption = stringResource(Res.string.shopping_loading))
                    } else {
                        AppLoadFailed(
                            title = stringResource(Res.string.shopping_load_failed),
                            error = state.error,
                            onRetryClick = { onAction(ShoppingListAction.OnRetryClick) },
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
    onAction: (ShoppingListAction) -> Unit,
    onOpenPlanner: () -> Unit,
    titleAction: (@Composable () -> Unit)?,
) {
    val spacing = CsuporkaTheme.spacing
    val manual = remember(list) { list.items.filterIsInstance<ShoppingItem.Manual>() }
    val byRecipe = remember(list) { list.items.filterIsInstance<ShoppingItem.FromRecipe>().groupBy { it.recipeId } }
    val isEmpty = manual.isEmpty() && list.recipes.isEmpty()
    val groups = buildList {
        if (manual.isNotEmpty()) add(manualGroup(manual, isRemoving, onAction))
        list.recipes.forEach { recipe -> add(recipeGroup(recipe, byRecipe[recipe.id].orEmpty(), onAction)) }
    }
    BoxWithConstraints {
        val hasTwoColumns = maxWidth / LocalDensity.current.fontScale >= TwoColumnsFrom
        LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {
            item(key = "title") {
                val dates = dateRange(list.from, list.to)
                Row(verticalAlignment = Alignment.Bottom) {
                    AppPageTitle(
                        title = stringResource(Res.string.shopping_title),
                        modifier = Modifier.weight(1f),
                        date = if (list.recipes.isEmpty()) dates else stringResource(Res.string.shopping_dates, dates),
                    )
                    if (titleAction != null) Box(Modifier.padding(end = spacing.space16)) { titleAction() }
                }
            }
            if (hasRefreshFailed) {
                item(key = "refresh failed") {
                    AppNote(
                        text = stringResource(Res.string.shopping_refresh_failed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = CsuporkaTheme.layout.contentInset, top = spacing.space14, end = spacing.space16),
                        tone = NoteTone.Rust,
                    )
                }
            }
            if (isEmpty) {
                item(key = "empty") {
                    AppEmptyState(
                        illustration = CsuporkaIcons.Illustration.basket,
                        title = stringResource(Res.string.shopping_empty_title),
                        body = stringResource(Res.string.shopping_empty_body),
                        actionText = stringResource(Res.string.shopping_empty_action),
                        actionVariant = ButtonVariant.Primary,
                        onActionClick = onOpenPlanner,
                    )
                }
            }
            if (hasTwoColumns) {
                item(key = "columns") { TwoColumns(groups) }
            } else {
                items(groups.flatten(), key = { it.key }) { it.content() }
            }
            item(key = "end") { Box(Modifier.height(spacing.space24)) }
        }
    }
}

/** The groups down the first column and then down the second (Figma 5.1 on a tablet). */
@Composable
private fun TwoColumns(groups: List<List<ListRow>>) {
    val firstColumn = groupsInFirstColumn(groups.map { it.size })
    Row(
        modifier = Modifier.fillMaxWidth().padding(end = CsuporkaTheme.spacing.space16),
        horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24),
    ) {
        listOf(groups.take(firstColumn), groups.drop(firstColumn)).forEach { column ->
            Column(Modifier.weight(1f)) {
                column.flatten().forEach { row -> key(row.key) { row.content() } }
            }
        }
    }
}

/** A row of the list; its [key] is unique in the whole list. */
private class ListRow(val key: String, val content: @Composable () -> Unit)

private fun manualGroup(
    items: List<ShoppingItem.Manual>,
    isRemoving: Boolean,
    onAction: (ShoppingListAction) -> Unit,
): List<ListRow> = buildList {
    add(
        ListRow("manual") {
            AppGroupHeader(
                days = "",
                title = stringResource(Res.string.shopping_manual_title),
                modifier = Modifier.padding(top = CsuporkaTheme.spacing.space16),
            )
        },
    )
    items.forEach { item ->
        add(
            ListRow(item.id.key) {
                AppShoppingItem(
                    name = item.text,
                    checked = item.checked,
                    onCheckedChange = { onAction(ShoppingListAction.OnCheckedChange(item.id, it)) },
                )
            },
        )
    }
    if (items.any { it.checked }) {
        add(
            ListRow("remove checked") {
                AppButton(
                    text = stringResource(Res.string.shopping_manual_remove_checked),
                    onClick = { onAction(ShoppingListAction.OnRemoveCheckedClick) },
                    modifier = Modifier.padding(start = CsuporkaTheme.layout.contentInset, top = CsuporkaTheme.spacing.space8),
                    variant = ButtonVariant.TextDanger,
                    enabled = !isRemoving,
                    icon = CsuporkaIcons.trash,
                )
            },
        )
    }
}

private fun recipeGroup(
    recipe: ShoppingRecipe,
    items: List<ShoppingItem.FromRecipe>,
    onAction: (ShoppingListAction) -> Unit,
): List<ListRow> = buildList {
    add(
        ListRow("recipe ${recipe.id.value}") {
            AppGroupHeader(
                days = shortDays(recipe.days),
                title = recipe.name,
                modifier = Modifier.padding(top = CsuporkaTheme.spacing.space16),
                daysDescription = spokenDays(recipe.days),
            )
        },
    )
    if (items.isEmpty()) {
        add(ListRow("description ${recipe.id.value}") { RecipeWithoutIngredients(recipe) })
    }
    items.forEach { item ->
        add(
            ListRow(item.id.key) {
                AppShoppingItem(
                    name = item.ingredient.name,
                    checked = item.checked,
                    onCheckedChange = { onAction(ShoppingListAction.OnCheckedChange(item.id, it)) },
                    quantity = "${item.ingredient.quantity} ${stringResource(item.ingredient.unit.label)}",
                )
            },
        )
    }
}

/** The list's keys are text, because Android can save only simple keys. */
private val ShoppingItemId.key: String get() = value.toString()

@Composable
private fun RecipeWithoutIngredients(recipe: ShoppingRecipe) {
    val uriHandler = LocalUriHandler.current
    val description = remember(recipe.description) { parseDescription(recipe.description) }
    val text = listOf(stringResource(Res.string.shopping_no_ingredients), description.text)
        .filter { it.isNotEmpty() }
        .joinToString(" ")
    Column {
        if (description.links.isEmpty()) {
            Text(
                text = text,
                modifier = Modifier.padding(
                    start = CsuporkaTheme.layout.contentInset,
                    top = CsuporkaTheme.spacing.space6,
                    end = CsuporkaTheme.spacing.space16,
                    bottom = CsuporkaTheme.spacing.space4,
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
