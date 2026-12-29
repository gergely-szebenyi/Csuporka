package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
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
        cell("Leírás").performTextInput("Kakaóval")
        cell("Mennyiség").performScrollTo().performTextInput("1/2")
        cell("Hozzávaló").performTextInput("Tej")
        onNodeWithContentDescription("Egység").performClick()
        onNodeWithText("csipet").assertIsDisplayed()
        onNodeWithText("dl").performClick()
        category("Tészta").performScrollTo().performClick()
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
        category("Hús").performScrollTo().assertIsOn()
        category("Hal").assertIsOff()
        category("Hús").performClick().assertIsOff()
    }

    @Test
    fun missingName_showsTheErrorUntilItIsTyped() = runComposeUiTest {
        show()
        onNodeWithText(MISSING_NAME).assertDoesNotExist()
        save().assertIsEnabled()

        category("Tészta").performScrollTo()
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
                RecipeFormScreen(state = state, isNew = isNew, onAction = { actions += it }, places = places)
                LaunchedEffect(place) { place?.let { places.show(it) } }
            }
        }
    }

    private fun ComposeUiTest.cell(label: String): SemanticsNodeInteraction =
        onNode(hasContentDescription(label) and hasSetTextAction())

    private fun ComposeUiTest.save() = onNodeWithText("Mentés")
    private fun ComposeUiTest.addLine() = onNode(hasText("Hozzávaló") and hasClickAction() and !hasSetTextAction())
    private fun ComposeUiTest.category(label: String) = onNodeWithText(label)

    private companion object {
        const val MISSING_NAME = "Add meg a recept nevét."
    }
}
