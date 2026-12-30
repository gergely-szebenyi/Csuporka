package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.height
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RecipeFormScreenUiTest {

    private val lentils = IngredientLine("500", MeasurementUnit.GRAM, "Lencse")
    private val onion = IngredientLine("2", MeasurementUnit.PIECE, "Vöröshagyma")

    private var state by mutableStateOf(RecipeFormState(RecipeFormFields()))
    private var place by mutableStateOf<ProblemPlace?>(null)
    private val actions = mutableListOf<RecipeFormAction>()
    private val fields get() = checkNotNull(state.fields)

    @Test
    fun typedTexts_andChoices_reachTheFields() = runComposeUiTest {
        show()
        onNodeWithText("Új recept").assertIsDisplayed()

        cell("Név").performTextInput("Tejbegríz")
        cell("Mennyiség").performScrollTo().performTextInput("1/2")
        cell("Hozzávaló").performTextInput("Tej")
        onNodeWithContentDescription("Egység").performClick()
        onNodeWithText("csipet").assertIsDisplayed()
        onNodeWithText("dl").performClick()
        foldedRow("Leírás").performScrollTo().performClick()
        cell("Leírás").assertIsFocused().performTextInput("Kakaóval")
        foldedRow("Kategóriák").performScrollTo().performClick()
        category("Tészta").performClick()
        closeSheet()
        save().performClick()

        onNodeWithText("csipet").assertDoesNotExist()
        onNodeWithContentDescription("Egység").assert(hasStateDescription("dl"))
        val draft = fields.toDraft()
        assertThat(draft.name).isEqualTo("Tejbegríz")
        assertThat(draft.description).isEqualTo("Kakaóval")
        assertThat(draft.ingredients).containsExactly(IngredientLine("1/2", MeasurementUnit.DECILITER, "Tej"))
        assertThat(draft.categories).isEqualTo(setOf(Category.PASTA))
        assertThat(actions).containsExactly(RecipeFormAction.OnSaveClick)
    }

    @Test
    fun existingRecipe_showsItsContent() = runComposeUiTest {
        val recipe = recipe("Lencsefőzelék", "Babérral", listOf(lentils), setOf(Category.MEAT))
        show(RecipeFormState(RecipeFormFields(recipe)), isNew = false)

        onNodeWithText("Recept szerkesztése").assertIsDisplayed()
        listOf("Lencsefőzelék", "Babérral", "500", "Lencse").forEach {
            onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
        onNodeWithText("Hús").performScrollTo().assertIsDisplayed()
        onNodeWithText("(nem kötelező)", substring = true, useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("Menny.", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun foldedDescription_isOneLine_andUnfoldsWithTheCursor() = runComposeUiTest {
        val description = "Első sor\n" + "Nagyon hosszú leírás. ".repeat(20).trim()
        show(RecipeFormState(RecipeFormFields(recipe(description = description))))
        cell("Leírás").assertDoesNotExist()
        val subtitle = onNodeWithText("Első sor Nagyon hosszú", substring = true, useUnmergedTree = true)
        subtitle.performScrollTo().getUnclippedBoundsInRoot().let { assertThat(it.height.value).isLessThan(30f) }

        foldedRow("Leírás").performClick()

        cell("Leírás").assertIsFocused().assert(hasText(description))
        foldedRow("Leírás").assertDoesNotExist()
    }

    @Test
    fun problemInTheDescription_isInView() = runComposeUiTest {
        show(RecipeFormState(RecipeFormFields(recipe(description = "a".repeat(5001)))))

        state = state.copy(showsProblems = true, isDescriptionOpen = true)
        place = ProblemPlace.Description

        cell("Leírás").assertIsDisplayed().assertIsFocused()
        onNodeWithText("Legfeljebb", substring = true, useUnmergedTree = true).assertExists()
        save().assertIsNotEnabled()
    }

    @Test
    fun categories_areChosenOnASheet_whichStaysOpen() = runComposeUiTest {
        show()
        foldedRow("Kategóriák").performScrollTo().performClick()

        category("Hús").assertIsOff().performClick().assertIsOn()
        category("Hal").performClick().assertIsOn()
        category("Főzelék").performClick()
        category("Hal").performClick().assertIsOff()
        closeSheet()

        category("Hús").assertDoesNotExist()
        foldedRow("Kategóriák").assert(hasText("Főzelék, Hús"))
    }

    @Test
    fun allCategories_canBeReadWithTheLargestText() = runComposeUiTest {
        state = RecipeFormState(RecipeFormFields(recipe(categories = Category.entries.toSet())))
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                CsuporkaTheme(darkTheme = false) { RecipeFormScreen(state = state, isNew = true, onAction = {}) }
            }
        }

        val names = onNodeWithText("Főzelék, Hús, Hal, Rizs, Krumpli, Tészta", useUnmergedTree = true)
        val title = onNodeWithText("Kategóriák", useUnmergedTree = true).performScrollTo()
        names.assertIsDisplayed()
        assertThat(names.getUnclippedBoundsInRoot().top.value)
            .isGreaterThanOrEqualTo(title.getUnclippedBoundsInRoot().bottom.value - 1f)
        val layouts = mutableListOf<TextLayoutResult>()
        val getLayout = checkNotNull(names.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action)
        assertThat(getLayout(layouts)).isTrue()
        val layout = layouts.single()
        assertThat(layout.multiParagraph.height).isLessThanOrEqualTo(layout.size.height + 1f)
    }

    @Test
    fun deleting_asksFirst_withTheSavedName() = runComposeUiTest {
        val fields = RecipeFormFields(recipe(name = "Lencse"))
        val loaded = RecipeFormState(fields, savedName = "Lencsefőzelék fasírttal")
        show(loaded, isNew = false)
        delete().performClick()

        state = loaded.copy(isDeleteDialogOpen = true)
        onNodeWithText("Törlöd a receptet?").assertIsDisplayed()
        onNodeWithText("A Lencsefőzelék fasírttal végleg kikerül a háztartás receptjei közül.").assertIsDisplayed()
        onNodeWithText("Mégse").performClick()
        onNodeWithText("Törlés").performClick()

        assertThat(actions).containsExactly(
            RecipeFormAction.OnDeleteClick,
            RecipeFormAction.OnDeleteCancel,
            RecipeFormAction.OnDeleteConfirm,
        )
    }

    @Test
    fun dialogOfANameWithAVowel_startsWithAz() = runComposeUiTest {
        val fields = RecipeFormFields(recipe())
        show(RecipeFormState(fields, savedName = "Almás pite", isDeleteDialogOpen = true), isNew = false)
        onNodeWithText("Az Almás pite végleg kikerül a háztartás receptjei közül.").assertIsDisplayed()

        state = RecipeFormState(fields, savedName = "Őszibarackos süti", isDeleteDialogOpen = true)
        onNodeWithText("Az Őszibarackos süti", substring = true).assertIsDisplayed()
    }

    @Test
    fun whileDeletingOrSaving_bothIconsAreDisabled_andAFailedDeleteSaysSo() = runComposeUiTest {
        val fields = RecipeFormFields(recipe())
        show(RecipeFormState(fields, isDeleting = true), isNew = false)
        delete().assertIsNotEnabled()
        save().assertIsNotEnabled()

        state = RecipeFormState(fields, isSaving = true)
        delete().assertIsNotEnabled()

        state = RecipeFormState(fields, hasDeleteFailed = true)
        onNodeWithText("Nem sikerült törölni a receptet. Próbáld újra.").assertIsDisplayed()
        delete().assertIsEnabled()
        save().assertIsEnabled()
    }

    @Test
    fun newRecipe_cannotBeDeleted() = runComposeUiTest {
        show()
        save().assertIsDisplayed()
        delete().assertDoesNotExist()
    }

    @Test
    fun missingName_showsTheErrorUntilItIsTyped() = runComposeUiTest {
        show()
        onNodeWithText(MISSING_NAME).assertDoesNotExist()
        save().assertIsEnabled()

        foldedRow("Kategóriák").performScrollTo()
        state = state.copy(showsProblems = true)
        place = ProblemPlace.Name
        onNodeWithText(MISSING_NAME, useUnmergedTree = true).assertIsDisplayed()
        cell("Név").assertIsDisplayed().assertIsFocused()
        save().assertIsNotEnabled()

        cell("Név").performTextInput("Bableves")
        onNodeWithText(MISSING_NAME, useUnmergedTree = true).assertDoesNotExist()
        save().assertIsEnabled()
    }

    @Test
    fun lineProblems_areUnderTheirLine() = runComposeUiTest {
        val fields = RecipeFormFields(recipe(ingredients = listOf(lentils.copy(quantity = "1".repeat(21)), onion)))
        fields.lines[1].unit = null
        show(RecipeFormState(fields, showsProblems = true))

        onNodeWithText("A mennyiség legfeljebb 20 karakter lehet.", useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
        onNodeWithText("Töltsd ki mindhárom mezőt, vagy töröld a sort.", useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
        save().assertIsNotEnabled()
    }

    @Test
    fun linesCanBeAddedAndRemoved() = runComposeUiTest {
        show(RecipeFormState(RecipeFormFields(recipe(ingredients = listOf(lentils, onion)))))

        onAllNodesWithContentDescription("Hozzávaló törlése")[0].performScrollTo().performClick()
        onNodeWithText("Lencse").assertDoesNotExist()
        onNodeWithText("Vöröshagyma").assertIsDisplayed()

        addLine().performScrollTo().performClick()
        onAllNodesWithContentDescription("Mennyiség").assertCountEquals(2)
        onAllNodesWithContentDescription("Mennyiség")[1].assertIsDisplayed().assertIsFocused()
    }

    @Test
    fun fiftyLines_areTheMost() = runComposeUiTest {
        show(RecipeFormState(RecipeFormFields(recipe(ingredients = List(50) { lentils }))))

        addLine().performScrollTo().assertIsNotEnabled()
        onAllNodesWithContentDescription("Hozzávaló törlése")[49].performClick()
        addLine().assertIsEnabled()
    }

    @Test
    fun savingAndItsFailures() = runComposeUiTest {
        val fields = RecipeFormFields(recipe())
        show(RecipeFormState(fields, isSaving = true))
        save().assertIsNotEnabled()

        state = RecipeFormState(fields, saveError = DataError.NoConnection)
        onNodeWithText("Nem sikerült menteni a receptet. Próbáld újra.").assertIsDisplayed()
        save().assertIsEnabled()

        state = RecipeFormState(fields, saveError = DataError.NotFound)
        onNodeWithText("Ezt a receptet közben valaki törölte, ezért nem tudjuk menteni.").assertIsDisplayed()
    }

    @Test
    fun recipeThatIsNotThere_cannotBeSaved() = runComposeUiTest {
        show(RecipeFormState(), isNew = false)
        onNodeWithText("Betöltjük a receptet…").assertIsDisplayed()
        save().assertDoesNotExist()

        state = RecipeFormState(loadError = DataError.NotFound)
        onNodeWithText("Ez a recept már nincs meg").assertIsDisplayed()
        save().assertDoesNotExist()

        state = RecipeFormState(loadError = DataError.Timeout)
        onNodeWithText("Újrapróbálás").performClick()
        assertThat(actions).containsExactly(RecipeFormAction.OnRetryClick)
    }

    @Test
    fun leaving_goesThroughTheDialog() = runComposeUiTest {
        show()
        onNodeWithContentDescription("Bezárás").performClick()
        state = state.copy(isDiscardDialogOpen = true)
        onNodeWithText("Elveted a változtatásokat?").assertIsDisplayed()

        onNodeWithText("Folytatom").performClick()
        onNodeWithText("Elvetem").performClick()

        assertThat(actions).containsExactly(
            RecipeFormAction.OnCloseClick,
            RecipeFormAction.OnDiscardCancel,
            RecipeFormAction.OnDiscardConfirm,
        )
    }

    private fun ComposeUiTest.show(initial: RecipeFormState = state, isNew: Boolean = true) {
        state = initial
        setContent {
            CsuporkaTheme(darkTheme = false) {
                val places = remember { RecipeFormPlaces() }
                RecipeFormScreen(state = state, isNew = isNew, onAction = ::act, places = places)
                LaunchedEffect(place) { place?.let { places.show(it) } }
            }
        }
    }

    /** Like the ViewModel, it unfolds the description; every other action is only noted. */
    private fun act(action: RecipeFormAction) {
        if (action == RecipeFormAction.OnDescriptionClick) {
            state = state.copy(isDescriptionOpen = true)
        } else {
            actions += action
        }
    }

    private fun ComposeUiTest.closeSheet() {
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss) and hasContentDescription("Bezárás"))
            .performSemanticsAction(SemanticsActions.Dismiss)
        waitForIdle()
    }

    private fun ComposeUiTest.foldedRow(title: String) =
        onNode(hasText(title) and hasClickAction() and !hasSetTextAction())

    private fun ComposeUiTest.cell(label: String): SemanticsNodeInteraction =
        onNode(hasContentDescription(label) and hasSetTextAction())

    private fun ComposeUiTest.save() = onNodeWithContentDescription("Mentés")
    private fun ComposeUiTest.delete() = onNodeWithContentDescription("Recept törlése")
    private fun ComposeUiTest.addLine() = onNode(hasText("Hozzávaló") and hasClickAction() and !hasSetTextAction())
    private fun ComposeUiTest.category(label: String) = onNode(hasText(label) and isToggleable())

    private companion object {
        const val MISSING_NAME = "Add meg a recept nevét."
    }
}
