package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppTag
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.icon
import com.prekogdevs.csuporka.mobile.domain.recipe.label
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_form_edit_title
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_back
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_body
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_title
import com.prekogdevs.csuporka.mobile.resources.recipe_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipe_loading
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Figma draws an ingredient line 30 high with its quantity in a column of 76 (no tokens). */
private val IngredientMinHeight = 30.dp
private val QuantityMinWidth = 76.dp

/** A long quantity wraps rather than take the name's room. */
private const val QUANTITY_MAX_PART = 0.4f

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
    LaunchedEffect(viewModel) { viewModel.onAction(RecipeDetailAction.OnShow) }
    RecipeDetailScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onBackToList = onBackToList,
    )
}

/** A recipe's details (Figma 4.3, 4.4). [onBackToList] is the way out when the recipe no longer exists. */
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
    val pageEdge = CsuporkaTheme.layout.pageEdge
    AppPage(topBar = { AppBackTopBar(onBackClick, action = editButton.takeIf { state.recipe != null }) }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            when {
                state.recipe != null -> RecipeDetails(state.recipe)
                state.loadError == null -> AppLoading(
                    caption = stringResource(Res.string.recipe_loading),
                    startInset = pageEdge,
                )
                state.loadError == DataError.NotFound -> AppEmptyState(
                    illustration = CsuporkaIcons.Illustration.pot,
                    title = stringResource(Res.string.recipe_gone_title),
                    body = stringResource(Res.string.recipe_gone_body),
                    actionText = stringResource(Res.string.recipe_gone_back),
                    actionVariant = ButtonVariant.Primary,
                    onActionClick = onBackToList,
                    startInset = pageEdge,
                )
                else -> AppLoadFailed(
                    title = stringResource(Res.string.recipe_load_failed),
                    error = state.loadError,
                    onRetryClick = { onAction(RecipeDetailAction.OnRetryClick) },
                    startInset = pageEdge,
                )
            }
        }
    }
}

@Composable
private fun RecipeDetails(recipe: Recipe) {
    val spacing = CsuporkaTheme.spacing
    val pageEdge = CsuporkaTheme.layout.pageEdge
    AppPageTitle(title = recipe.name, size = PageTitleSize.Title, startInset = pageEdge)
    Column(Modifier.padding(start = pageEdge, end = pageEdge, bottom = spacing.space24)) {
        if (recipe.categories.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = spacing.space12),
                horizontalArrangement = Arrangement.spacedBy(spacing.space6),
                verticalArrangement = Arrangement.spacedBy(spacing.space6),
            ) {
                recipe.categories.sorted().forEach { AppTag(label = stringResource(it.label), icon = it.icon) }
            }
        }
        if (recipe.ingredients.isNotEmpty()) {
            Ingredients(recipe.ingredients, Modifier.padding(top = spacing.space18))
        }
        if (recipe.description.isNotBlank()) {
            Text(
                text = descriptionText(recipe.description, onOpen = LocalUriHandler.current::openInBrowser),
                modifier = Modifier.padding(top = spacing.space16),
                style = CsuporkaTheme.typography.bodyRegular,
                color = CsuporkaTheme.colors.onSurfaceVariant,
            )
        }
    }
}

/** The lines with their quantities in a column, which is as wide as the widest of them, within limits. */
@Composable
private fun Ingredients(lines: List<IngredientLine>, modifier: Modifier) {
    val style = CsuporkaTheme.typography.bodyStrongSmall
    val gap = CsuporkaTheme.spacing.space12
    val quantities = lines.map { "${it.quantity} ${stringResource(it.unit.label)}" }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widest = remember(quantities, style, measurer, density) {
        with(density) { quantities.maxOf { measurer.measure(it, style).size.width }.toDp() }
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val quantityWidth = min(max(widest + gap, QuantityMinWidth), maxWidth * QUANTITY_MAX_PART)
        Column {
            lines.forEachIndexed { index, line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {}
                        .heightIn(min = IngredientMinHeight)
                        .padding(vertical = CsuporkaTheme.spacing.space4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = quantities[index],
                        modifier = Modifier.width(quantityWidth).padding(end = gap),
                        style = style,
                        color = CsuporkaTheme.colors.onSurfaceVariant,
                    )
                    Text(
                        text = line.name,
                        modifier = Modifier.weight(1f),
                        style = CsuporkaTheme.typography.bodyItem,
                        color = CsuporkaTheme.colors.onSurface,
                    )
                }
            }
        }
    }
}

/** The [description] with its links, which call [onOpen] with their address. */
@Composable
private fun descriptionText(description: String, onOpen: (String) -> Unit): AnnotatedString {
    val links = remember(description) { findLinks(description) }
    val linkStyle = TextLinkStyles(
        SpanStyle(
            color = CsuporkaTheme.colors.honeyText,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
        ),
    )
    return buildAnnotatedString {
        append(description)
        links.forEach { (start, end, link) ->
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
