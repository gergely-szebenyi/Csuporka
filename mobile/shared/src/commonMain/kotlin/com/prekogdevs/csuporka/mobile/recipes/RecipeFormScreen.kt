package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppCloseTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppDialog
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppTextField
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.MAX_INGREDIENT_LINES
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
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
import com.prekogdevs.csuporka.mobile.resources.recipe_form_add_line
import com.prekogdevs.csuporka.mobile.resources.recipe_form_categories
import com.prekogdevs.csuporka.mobile.resources.recipe_form_description
import com.prekogdevs.csuporka.mobile.resources.recipe_form_description_hint
import com.prekogdevs.csuporka.mobile.resources.recipe_form_description_placeholder
import com.prekogdevs.csuporka.mobile.resources.recipe_form_discard_body
import com.prekogdevs.csuporka.mobile.resources.recipe_form_discard_cancel
import com.prekogdevs.csuporka.mobile.resources.recipe_form_discard_confirm
import com.prekogdevs.csuporka.mobile.resources.recipe_form_discard_title
import com.prekogdevs.csuporka.mobile.resources.recipe_form_edit_title
import com.prekogdevs.csuporka.mobile.resources.recipe_form_name
import com.prekogdevs.csuporka.mobile.resources.recipe_form_name_missing
import com.prekogdevs.csuporka.mobile.resources.recipe_form_new_title
import com.prekogdevs.csuporka.mobile.resources.recipe_form_save
import com.prekogdevs.csuporka.mobile.resources.recipe_form_save_failed
import com.prekogdevs.csuporka.mobile.resources.recipe_form_save_gone
import com.prekogdevs.csuporka.mobile.resources.recipe_form_too_long
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_body
import com.prekogdevs.csuporka.mobile.resources.recipe_gone_title
import com.prekogdevs.csuporka.mobile.resources.recipe_ingredients
import com.prekogdevs.csuporka.mobile.resources.recipe_load_failed
import com.prekogdevs.csuporka.mobile.resources.recipe_loading
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Edits the recipe [recipeId], or a new one when it is `null`. */
@Composable
internal fun RecipeFormRoot(
    recipeId: RecipeId?,
    onClose: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: RecipeFormViewModel = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnDeleted by rememberUpdatedState(onDeleted)
    val places = remember { RecipeFormPlaces() }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    RecipeFormEvent.Closed -> currentOnClose()
                    is RecipeFormEvent.ProblemFound -> places.show(event.place)
                    RecipeFormEvent.Failed -> places.showTop()
                    RecipeFormEvent.Deleted -> currentOnDeleted()
                }
            }
        }
    }
    // An unchanged form closes the way the system closes any screen.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.fields?.hasChanged == true,
        onBackCompleted = { viewModel.onAction(RecipeFormAction.OnCloseClick) },
    )
    RecipeFormScreen(state = state, isNew = recipeId == null, onAction = viewModel::onAction, places = places)
}

/** Lets the form move to one of its places. */
@Stable
internal class RecipeFormPlaces {
    val top = BringIntoViewRequester()
    val name = FocusRequester()

    /** Set until the description has the cursor, because its field may not be there yet. */
    var isDescriptionAwaited by mutableStateOf(false)
    private val lines = mutableMapOf<Int, BringIntoViewRequester>()

    fun line(key: Int): BringIntoViewRequester = lines.getOrPut(key) { BringIntoViewRequester() }

    suspend fun showTop() = top.bringIntoView()

    suspend fun show(place: ProblemPlace) {
        when (place) {
            ProblemPlace.Name -> name.requestFocus()
            ProblemPlace.Description -> isDescriptionAwaited = true
            is ProblemPlace.Line -> line(place.key).bringIntoView()
        }
    }
}

/** The form for a new and for an existing recipe (Figma 4.5-4.7, 4.9), with the delete dialog (Figma 4.8). */
@Composable
internal fun RecipeFormScreen(
    state: RecipeFormState,
    isNew: Boolean,
    onAction: (RecipeFormAction) -> Unit,
    places: RecipeFormPlaces = remember { RecipeFormPlaces() },
) {
    val fields = state.fields
    val problems = if (fields != null && state.showsProblems) {
        remember(fields) { derivedStateOf { fields.problems() } }.value
    } else {
        RecipeFormProblems()
    }
    val pageEdge = CsuporkaTheme.layout.pageEdge
    AppPage(
        topBar = {
            AppCloseTopBar(
                onCloseClick = { onAction(RecipeFormAction.OnCloseClick) },
                action = if (fields == null) {
                    null
                } else {
                    {
                        Row {
                            if (!isNew) {
                                AppIconButton(
                                    icon = CsuporkaIcons.trash,
                                    contentDescription = stringResource(Res.string.recipe_delete),
                                    onClick = { onAction(RecipeFormAction.OnDeleteClick) },
                                    tint = CsuporkaTheme.colors.rust,
                                    enabled = !state.isBusy,
                                )
                            }
                            AppIconButton(
                                icon = CsuporkaIcons.check,
                                contentDescription = stringResource(Res.string.recipe_form_save),
                                onClick = { onAction(RecipeFormAction.OnSaveClick) },
                                enabled = !state.isBusy && problems.first == null,
                            )
                        }
                    }
                },
            )
        },
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            AppPageTitle(
                title = stringResource(if (isNew) Res.string.recipe_form_new_title else Res.string.recipe_form_edit_title),
                modifier = Modifier.bringIntoViewRequester(places.top),
                size = PageTitleSize.Title,
                startInset = pageEdge,
            )
            when {
                fields != null -> RecipeForm(
                    fields = fields,
                    problems = problems,
                    failure = failureText(state),
                    isDescriptionOpen = state.isDescriptionOpen,
                    onDescriptionClick = { onAction(RecipeFormAction.OnDescriptionClick) },
                    places = places,
                )
                state.loadError == null -> AppLoading(
                    caption = stringResource(Res.string.recipe_loading),
                    startInset = pageEdge,
                )
                state.loadError == DataError.NotFound -> AppEmptyState(
                    illustration = CsuporkaIcons.Illustration.pot,
                    title = stringResource(Res.string.recipe_gone_title),
                    body = stringResource(Res.string.recipe_gone_body),
                    startInset = pageEdge,
                )
                else -> AppLoadFailed(
                    title = stringResource(Res.string.recipe_load_failed),
                    error = state.loadError,
                    onRetryClick = { onAction(RecipeFormAction.OnRetryClick) },
                    startInset = pageEdge,
                )
            }
        }
    }
    if (state.isDiscardDialogOpen) {
        AppDialog(
            title = stringResource(Res.string.recipe_form_discard_title),
            body = stringResource(Res.string.recipe_form_discard_body),
            confirmLabel = stringResource(Res.string.recipe_form_discard_confirm),
            cancelLabel = stringResource(Res.string.recipe_form_discard_cancel),
            onConfirm = { onAction(RecipeFormAction.OnDiscardConfirm) },
            onCancel = { onAction(RecipeFormAction.OnDiscardCancel) },
        )
    }
    if (state.isDeleteDialogOpen) {
        AppDialog(
            title = stringResource(Res.string.recipe_delete_title),
            body = deleteDialogText(state.savedName),
            confirmLabel = stringResource(Res.string.recipe_delete_confirm),
            cancelLabel = stringResource(Res.string.recipe_delete_cancel),
            onConfirm = { onAction(RecipeFormAction.OnDeleteConfirm) },
            onCancel = { onAction(RecipeFormAction.OnDeleteCancel) },
        )
    }
}

/** What the top of the form says after a failed save or delete. */
@Composable
private fun failureText(state: RecipeFormState): String? = when {
    state.hasDeleteFailed -> stringResource(Res.string.recipe_delete_failed)
    state.saveError == DataError.NotFound -> stringResource(Res.string.recipe_form_save_gone)
    state.saveError != null -> stringResource(Res.string.recipe_form_save_failed)
    else -> null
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
private fun RecipeForm(
    fields: RecipeFormFields,
    problems: RecipeFormProblems,
    failure: String?,
    isDescriptionOpen: Boolean,
    onDescriptionClick: () -> Unit,
    places: RecipeFormPlaces,
) {
    val spacing = CsuporkaTheme.spacing
    val pageEdge = CsuporkaTheme.layout.pageEdge
    Column(Modifier.padding(start = pageEdge, top = spacing.space24, end = pageEdge, bottom = spacing.space24)) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.space16)) {
            if (failure != null) AppNote(text = failure, modifier = Modifier.fillMaxWidth(), tone = NoteTone.Rust)
            AppTextField(
                state = fields.name,
                label = stringResource(Res.string.recipe_form_name),
                modifier = Modifier.focusRequester(places.name),
                isError = problems.name != null,
                errorMessage = problems.name?.let { textProblemText(it) },
                keyboardOptions = SentenceKeyboard.copy(imeAction = ImeAction.Next),
            )
            Ingredients(fields, problems.lines, places)
        }
        Spacer(Modifier.height(spacing.space14))
        if (isDescriptionOpen) {
            DescriptionField(fields.description, problems.description, places)
        } else {
            FoldedRow(
                title = stringResource(Res.string.recipe_form_description),
                onClick = {
                    places.isDescriptionAwaited = true
                    onDescriptionClick()
                },
                subtitle = fields.description.text.trim().replace(Whitespace, " ").ifEmpty { null },
            )
        }
        Categories(fields)
    }
}

@Composable
private fun DescriptionField(state: TextFieldState, problem: TextProblem?, places: RecipeFormPlaces) {
    val focus = remember { FocusRequester() }
    AppTextField(
        state = state,
        label = stringResource(Res.string.recipe_form_description),
        modifier = Modifier.focusRequester(focus),
        placeholder = stringResource(Res.string.recipe_form_description_placeholder),
        hint = stringResource(Res.string.recipe_form_description_hint),
        isError = problem != null,
        errorMessage = problem?.let { textProblemText(it) },
        multiline = true,
        keyboardOptions = SentenceKeyboard,
    )
    if (places.isDescriptionAwaited) {
        LaunchedEffect(Unit) {
            focus.requestFocus()
            places.isDescriptionAwaited = false
        }
    }
}

@Composable
private fun Categories(fields: RecipeFormFields) {
    val focusManager = LocalFocusManager.current
    var isSheetOpen by rememberSaveable { mutableStateOf(false) }
    val names = fields.categories.sorted().map { stringResource(it.label) }
    FoldedRow(
        title = stringResource(Res.string.recipe_form_categories),
        onClick = {
            // Otherwise the keyboard would come back over the sheet.
            focusManager.clearFocus()
            isSheetOpen = true
        },
        value = names.joinToString().ifEmpty { null },
    )
    if (isSheetOpen) {
        CategorySheet(chosen = fields.categories, onToggle = fields::toggle, onDismiss = { isSheetOpen = false })
    }
}

@Composable
private fun Ingredients(fields: RecipeFormFields, problems: Map<Int, LineProblem>, places: RecipeFormPlaces) {
    val focusManager = LocalFocusManager.current
    var addedLine by remember { mutableStateOf<Int?>(null) }
    var lineChoosingUnit by remember { mutableStateOf<IngredientFields?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space8)) {
        GroupLabel(stringResource(Res.string.recipe_ingredients))
        fields.lines.forEach { line ->
            key(line.key) {
                val quantityFocus = remember { FocusRequester() }
                IngredientRow(
                    line = line,
                    problem = problems[line.key],
                    onUnitClick = {
                        // Otherwise the keyboard would come back over the sheet.
                        focusManager.clearFocus()
                        lineChoosingUnit = line
                    },
                    onRemoveClick = { fields.removeLine(line) },
                    modifier = Modifier.bringIntoViewRequester(places.line(line.key)),
                    quantityFocus = quantityFocus,
                )
                if (addedLine == line.key) {
                    LaunchedEffect(Unit) {
                        quantityFocus.requestFocus()
                        addedLine = null
                    }
                }
            }
        }
        AppButton(
            text = stringResource(Res.string.recipe_form_add_line),
            onClick = { addedLine = fields.addLine().key },
            variant = ButtonVariant.Text,
            enabled = fields.lines.size < MAX_INGREDIENT_LINES,
            icon = CsuporkaIcons.plus,
        )
    }
    lineChoosingUnit?.let { line ->
        UnitSheet(
            chosen = line.unit,
            onChoose = {
                line.unit = it
                lineChoosingUnit = null
            },
            onDismiss = { lineChoosingUnit = null },
        )
    }
}

/** The label of a group of controls, in the look of a field's label. */
@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        style = CsuporkaTheme.typography.labelDefault,
        color = CsuporkaTheme.colors.onSurfaceVariant,
    )
}

@Composable
private fun textProblemText(problem: TextProblem): String = when (problem) {
    TextProblem.Missing -> stringResource(Res.string.recipe_form_name_missing)
    is TextProblem.TooLong -> stringResource(Res.string.recipe_form_too_long, problem.max)
}

private val Whitespace = Regex("\\s+")
private val SentenceKeyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)

@Composable
private fun RecipeFormPreview(state: RecipeFormState, darkTheme: Boolean, isNew: Boolean = false) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(800.dp)) {
            RecipeFormScreen(state = state, isNew = isNew, onAction = {})
        }
    }
}

private val filledPreview = RecipeFormState(RecipeFormFields(sampleRecipes.first { it.ingredients.size > 5 }))
private val missingNamePreview = RecipeFormState(RecipeFormFields(), showsProblems = true, isDescriptionOpen = true)

@Preview(name = "Recipe form, light")
@Composable
private fun FormLightPreview() = RecipeFormPreview(filledPreview, darkTheme = false)

@Preview(name = "Recipe form, dark")
@Composable
private fun FormDarkPreview() = RecipeFormPreview(filledPreview, darkTheme = true)

@Preview(name = "Recipe form, missing name, light")
@Composable
private fun MissingNameLightPreview() = RecipeFormPreview(missingNamePreview, darkTheme = false, isNew = true)

@Preview(name = "Recipe form, missing name, dark")
@Composable
private fun MissingNameDarkPreview() = RecipeFormPreview(missingNamePreview, darkTheme = true, isNew = true)
