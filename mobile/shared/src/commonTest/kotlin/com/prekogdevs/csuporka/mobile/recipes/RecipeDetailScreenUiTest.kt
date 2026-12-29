package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollTo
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
class RecipeDetailScreenUiTest {

    private var state by mutableStateOf(RecipeDetailState())
    private val actions = mutableListOf<RecipeDetailAction>()
    private val openedUrls = mutableListOf<String>()
    private var backToListClicks = 0
    private var editClicks = 0

    private val lentils = IngredientLine("500", MeasurementUnit.GRAM, "Lencse")

    @Test
    fun fullRecipe_showsEverything() = runComposeUiTest {
        show(
            RecipeDetailState(
                recipe(
                    name = "Lencsefőzelék fasírttal",
                    description = "Első sor\nMásodik sor",
                    ingredients = listOf(lentils, IngredientLine("2", MeasurementUnit.PIECE, "Tojás")),
                    categories = setOf(Category.MEAT, Category.VEGETABLE_STEW),
                ),
            ),
        )

        val texts = listOf(
            "Lencsefőzelék fasírttal", "Főzelék", "Hús", "Első sor\nMásodik sor", "Hozzávalók", "Lencse", "500 g",
            "Tojás", "2 db", DELETE,
        )
        texts.forEach { onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        onNodeWithText(OPEN).assertDoesNotExist()
        onNodeWithText(NOTE).assertDoesNotExist()
    }

    @Test
    fun pencil_isThereOnlyWithARecipe() = runComposeUiTest {
        show(RecipeDetailState())
        onNodeWithContentDescription("Recept szerkesztése").assertDoesNotExist()

        state = RecipeDetailState(recipe())
        onNodeWithContentDescription("Recept szerkesztése").performClick()
        assertThat(editClicks).isEqualTo(1)
    }

    @Test
    fun recipeWithOnlyAName_leavesOutEveryOtherPart() = runComposeUiTest {
        show(RecipeDetailState(recipe(name = "Bableves")))

        onNodeWithText("Bableves").assertIsDisplayed()
        onNodeWithText(DELETE).assertIsDisplayed()
        onNodeWithText("Hozzávalók").assertDoesNotExist()
        onNodeWithText("Link a leírásból").assertDoesNotExist()
        onNodeWithText(NOTE).assertDoesNotExist()
    }

    @Test
    fun linkOnItsOwnLine_isOnlyOnItsCard_withTheNoteAboutTheShoppingList() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "Anya receptje\nstreetkitchen.hu/rantott-hal")))

        onNodeWithText("Anya receptje").assertIsDisplayed()
        onNodeWithText("streetkitchen.hu/rantott-hal").assertIsDisplayed()
        onNodeWithText(NOTE).performScrollTo().assertIsDisplayed()

        onNodeWithText(OPEN).performScrollTo().performClick()
        assertThat(openedUrls).containsExactly("https://streetkitchen.hu/rantott-hal")
    }

    @Test
    fun linkInASentence_opensFromTheTextAndFromItsCard() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "Innen: https://example.com/lecso", ingredients = listOf(lentils))))

        onNodeWithText("Innen: https://example.com/lecso").performFirstLinkClick()
        onNodeWithText(OPEN).performScrollTo().performClick()

        assertThat(openedUrls).containsExactly("https://example.com/lecso", "https://example.com/lecso")
        onNodeWithText(NOTE).assertDoesNotExist()
    }

    @Test
    fun severalLinks_haveACardEach_andTheSameLinkOnlyOne() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "a.hu/1\nb.hu/2\na.hu/1")))

        onAllNodesWithText(OPEN).assertCountEquals(2)
    }

    @Test
    fun phoneWithoutABrowser_ignoresTheTap() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "a.hu/1"))) { throw IllegalArgumentException("Can't open $it.") }

        onNodeWithText(OPEN).performClick()

        onNodeWithText(OPEN).assertIsDisplayed()
    }

    @Test
    fun deleting_asksFirst() = runComposeUiTest {
        val recipe = recipe(name = "Lencsefőzelék fasírttal")
        show(RecipeDetailState(recipe))
        onNodeWithText(DELETE).performClick()

        state = RecipeDetailState(recipe, isDeleteDialogOpen = true)
        onNodeWithText("Törlöd a receptet?").assertIsDisplayed()
        onNodeWithText("A Lencsefőzelék fasírttal végleg kikerül a háztartás receptjei közül.").assertIsDisplayed()
        onNodeWithText("Mégse").performClick()
        onNodeWithText("Törlés").performClick()

        assertThat(actions).containsExactly(
            RecipeDetailAction.OnDeleteClick,
            RecipeDetailAction.OnDeleteCancel,
            RecipeDetailAction.OnDeleteConfirm,
        )
    }

    @Test
    fun dialogOfANameWithAVowel_startsWithAz() = runComposeUiTest {
        show(RecipeDetailState(recipe(name = "Almás pite"), isDeleteDialogOpen = true))
        onNodeWithText("Az Almás pite végleg kikerül a háztartás receptjei közül.").assertIsDisplayed()

        state = RecipeDetailState(recipe(name = "Őszibarackos süti"), isDeleteDialogOpen = true)
        onNodeWithText("Az Őszibarackos süti", substring = true).assertIsDisplayed()
    }

    @Test
    fun whileDeleting_theButtonIsDisabled_andAFailureSaysSo() = runComposeUiTest {
        show(RecipeDetailState(recipe(), isDeleting = true))
        onNodeWithText(DELETE).assertIsNotEnabled()

        state = RecipeDetailState(recipe(), hasDeleteFailed = true)

        onNodeWithText("Nem sikerült törölni a receptet. Próbáld újra.").assertIsDisplayed()
        onNodeWithText(DELETE).assertIsEnabled()
    }

    @Test
    fun loadingAndFailure_haveTheirOwnTexts() = runComposeUiTest {
        show(RecipeDetailState())
        onNodeWithText("Betöltjük a receptet…").assertIsDisplayed()

        state = RecipeDetailState(loadError = DataError.Timeout)
        onNodeWithText("Most nem érjük el a receptet").assertIsDisplayed()
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()

        assertThat(actions).containsExactly(RecipeDetailAction.OnRetryClick)
    }

    @Test
    fun missingRecipe_leadsBackToTheCollection() = runComposeUiTest {
        show(RecipeDetailState(loadError = DataError.NotFound))

        onNodeWithText("Ez a recept már nincs meg").assertIsDisplayed()
        onNodeWithText("Újrapróbálás").assertDoesNotExist()
        onNodeWithText("Vissza a receptekhez").performScrollTo().performClick()

        assertThat(listOf(backToListClicks)).containsExactly(1)
    }

    private fun ComposeUiTest.show(initial: RecipeDetailState, onOpenUri: (String) -> Unit = { openedUrls += it }) {
        state = initial
        val uriHandler = object : UriHandler {
            override fun openUri(uri: String) = onOpenUri(uri)
        }
        setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                CsuporkaTheme(darkTheme = false) {
                    RecipeDetailScreen(
                        state = state,
                        onAction = { actions += it },
                        onBackClick = {},
                        onEditClick = { editClicks++ },
                        onBackToList = { backToListClicks++ },
                    )
                }
            }
        }
    }

    private companion object {
        const val DELETE = "Recept törlése"
        const val OPEN = "Megnyitás böngészőben"
        const val NOTE = "Ehhez a recepthez nincs hozzávalólista, a bevásárlólistán a link jelenik meg."
    }
}
