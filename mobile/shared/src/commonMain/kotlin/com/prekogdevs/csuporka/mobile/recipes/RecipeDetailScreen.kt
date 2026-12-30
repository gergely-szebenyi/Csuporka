package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppDialog
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppSectionHeader
import com.prekogdevs.csuporka.mobile.designsystem.component.AppShoppingItem
import com.prekogdevs.csuporka.mobile.designsystem.component.AppTag
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_delete
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_body_consonant
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_body_vowel
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_cancel
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_confirm
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_failed
import com.prekogdevs.csuporka.mobile.resources.recipe_delete_title
import com.prekogdevs.csuporka.mobile.resources.recipe_form_edit_title
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_back
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_body
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_title
import com.prekogdevs.csuporka.mobile.resources.recipe_ingredients
import com.prekogdevs.csuporka.mobile.resources.recipe_link_only_note
import com.prekogdevs.csuporka.mobile.resources.recipe_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipe_loading
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Each screen of a recipe opens with its own ViewModel, which gets the [recipeId] from Koin. */
@Composable
internal fun RecipeDetailRoot(
    recipeId: RecipeId,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onBackToList: () -> Unit,
    viewModel: RecipeDetailViewModel = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnBackToList by rememberUpdatedState(onBackToList)
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    RecipeDetailEvent.Deleted -> currentOnBackToList()
                }
            }
        }
    }
    LaunchedEffect(viewModel) { viewModel.onAction(RecipeDetailAction.OnShow) }
    RecipeDetailScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onBackToList = onBackToList,
    )
}

/**
 * A recipe's details (Figma 4.3, 4.4), with the delete dialog (Figma 4.8). [onBackToList] is the
 * way out when the recipe no longer exists.
 */
@Composable
internal fun RecipeDetailScreen(
    state: RecipeDetailState,
    onAction: (RecipeDetailAction) -> Unit,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onBackToList: () -> Unit,
) {
    val editButton: @Composable () -> Unit = {
        AppIconButton(
            icon = CsuporkaIcons.pen,
            contentDescription = stringResource(Res.string.recipe_form_edit_title),
            onClick = onEditClick,
        )
    }
    AppPage(topBar = { AppBackTopBar(onBackClick, action = editButton.takeIf { state.recipe != null }) }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            when {
                state.recipe != null -> RecipeDetails(
                    recipe = state.recipe,
                    isDeleting = state.isDeleting,
                    hasDeleteFailed = state.hasDeleteFailed,
                    onDeleteClick = { onAction(RecipeDetailAction.OnDeleteClick) },
                )
                state.loadError == null -> AppLoading(caption = stringResource(Res.string.recipe_loading))
                state.loadError == DataError.NotFound -> AppEmptyState(
                    illustration = CsuporkaIcons.Illustration.pot,
                    title = stringResource(Res.string.recipe_gone_title),
                    body = stringResource(Res.string.recipe_gone_body),
                    actionText = stringResource(Res.string.recipe_gone_back),
                    actionVariant = ButtonVariant.Primary,
                    onActionClick = onBackToList,
                )
                else -> AppLoadFailed(
                    title = stringResource(Res.string.recipe_load_failed),
                    error = state.loadError,
                    onRetryClick = { onAction(RecipeDetailAction.OnRetryClick) },
                )
            }
        }
    }
    if (state.isDeleteDialogOpen && state.recipe != null) {
        AppDialog(
            title = stringResource(Res.string.recipe_delete_title),
            body = deleteDialogText(state.recipe.name),
            confirmLabel = stringResource(Res.string.recipe_delete_confirm),
            cancelLabel = stringResource(Res.string.recipe_delete_cancel),
            onConfirm = { onAction(RecipeDetailAction.OnDeleteConfirm) },
            onCancel = { onAction(RecipeDetailAction.OnDeleteCancel) },
        )
    }
}

@Composable
private fun RecipeDetails(
    recipe: Recipe,
    isDeleting: Boolean,
    hasDeleteFailed: Boolean,
    onDeleteClick: () -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    val contentInset = CsuporkaTheme.layout.contentInset
    val uriHandler = LocalUriHandler.current
    val description = remember(recipe.description) { parseDescription(recipe.description) }

    AppPageTitle(title = recipe.name, size = PageTitleSize.Title)
    if (recipe.categories.isNotEmpty()) {
        FlowRow(
            modifier = Modifier.padding(start = contentInset, top = spacing.space12, end = spacing.space20),
            horizontalArrangement = Arrangement.spacedBy(spacing.space6),
            verticalArrangement = Arrangement.spacedBy(spacing.space6),
        ) {
            recipe.categories.sorted().forEach { AppTag(label = stringResource(it.label), icon = it.icon) }
        }
    }
    if (description.text.isNotEmpty()) {
        Text(
            text = descriptionText(description, onOpen = uriHandler::openInBrowser),
            modifier = Modifier.padding(start = contentInset, top = spacing.space16, end = spacing.space20),
            style = CsuporkaTheme.typography.bodyRegular,
            color = CsuporkaTheme.colors.onSurfaceVariant,
        )
    }
    if (description.links.isNotEmpty()) {
        Column(Modifier.padding(start = contentInset, top = spacing.space18)) {
            description.links.forEach { link ->
                LinkCard(label = link.label, onOpenClick = { uriHandler.openInBrowser(link.url) })
            }
        }
    }
    if (recipe.ingredients.isNotEmpty()) {
        AppSectionHeader(title = stringResource(Res.string.recipe_ingredients))
        recipe.ingredients.forEach { line ->
            AppShoppingItem(
                name = line.name,
                checked = false,
                onCheckedChange = null,
                quantity = "${line.quantity} ${stringResource(line.unit.label)}",
            )
        }
    } else if (description.links.isNotEmpty()) {
        AppNote(
            text = stringResource(Res.string.recipe_link_only_note),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = contentInset, top = spacing.space20, end = spacing.space16),
        )
    }
    if (hasDeleteFailed) {
        AppNote(
            text = stringResource(Res.string.recipe_delete_failed),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = contentInset, top = spacing.space20, end = spacing.space16),
            tone = NoteTone.Rust,
        )
    }
    AppButton(
        text = stringResource(Res.string.recipe_delete),
        onClick = onDeleteClick,
        modifier = Modifier.padding(start = contentInset, top = spacing.space22, bottom = spacing.space24),
        variant = ButtonVariant.TextDanger,
        enabled = !isDeleting,
        icon = CsuporkaIcons.trash,
    )
}

/** The description with its links, which call [onOpen] with their address. */
@Composable
private fun descriptionText(description: ParsedDescription, onOpen: (String) -> Unit): AnnotatedString {
    val linkStyle = TextLinkStyles(
        SpanStyle(color = CsuporkaTheme.colors.honeyText, textDecoration = TextDecoration.Underline),
    )
    return buildAnnotatedString {
        append(description.text)
        description.ranges.forEach { (start, end, link) ->
            addLink(LinkAnnotation.Url(link.url, linkStyle) { onOpen(link.url) }, start, end)
        }
    }
}

/** Android throws when no app can open a web address; then nothing happens. */
internal fun UriHandler.openInBrowser(url: String) {
    try {
        openUri(url)
    } catch (_: IllegalArgumentException) {
    }
}

/** The dialog's sentence, with the article that the [name] needs. */
@Composable
private fun deleteDialogText(name: String): String {
    val startsWithVowel = name.trimStart().firstOrNull()?.lowercaseChar() in Vowels
    val text = if (startsWithVowel) Res.string.recipe_delete_body_vowel else Res.string.recipe_delete_body_consonant
    return stringResource(text, name)
}

private val Vowels = "aáeéiíoóöőuúüű".toSet()

@Composable
private fun RecipeDetailPreview(state: RecipeDetailState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(700.dp)) {
            RecipeDetailScreen(state = state, onAction = {}, onBackClick = {}, onEditClick = {}, onBackToList = {})
        }
    }
}

private val previewWithIngredients = sampleRecipes.first { it.ingredients.size > 5 }
private val previewWithLink = sampleRecipes.first { it.ingredients.isEmpty() }

@Preview(name = "Recipe, light")
@Composable
private fun IngredientsLightPreview() =
    RecipeDetailPreview(RecipeDetailState(previewWithIngredients), darkTheme = false)

@Preview(name = "Recipe, dark")
@Composable
private fun IngredientsDarkPreview() =
    RecipeDetailPreview(RecipeDetailState(previewWithIngredients), darkTheme = true)

@Preview(name = "Recipe with a link, light")
@Composable
private fun LinkLightPreview() = RecipeDetailPreview(RecipeDetailState(previewWithLink), darkTheme = false)

@Preview(name = "Recipe with a link, dark")
@Composable
private fun LinkDarkPreview() = RecipeDetailPreview(RecipeDetailState(previewWithLink), darkTheme = true)

@Preview(name = "Recipe, delete failed, light")
@Composable
private fun DeleteFailedLightPreview() =
    RecipeDetailPreview(RecipeDetailState(previewWithLink, hasDeleteFailed = true), darkTheme = false)

@Preview(name = "Recipe, delete failed, dark")
@Composable
private fun DeleteFailedDarkPreview() =
    RecipeDetailPreview(RecipeDetailState(previewWithLink, hasDeleteFailed = true), darkTheme = true)

@Preview(name = "Recipe, gone, light")
@Composable
private fun GoneLightPreview() =
    RecipeDetailPreview(RecipeDetailState(loadError = DataError.NotFound), darkTheme = false)

@Preview(name = "Recipe, gone, dark")
@Composable
private fun GoneDarkPreview() =
    RecipeDetailPreview(RecipeDetailState(loadError = DataError.NotFound), darkTheme = true)

@Preview(name = "Recipe, failed, light")
@Composable
private fun DetailFailedLightPreview() =
    RecipeDetailPreview(RecipeDetailState(loadError = DataError.Timeout), darkTheme = false)

@Preview(name = "Recipe, failed, dark")
@Composable
private fun DetailFailedDarkPreview() =
    RecipeDetailPreview(RecipeDetailState(loadError = DataError.Server), darkTheme = true)
