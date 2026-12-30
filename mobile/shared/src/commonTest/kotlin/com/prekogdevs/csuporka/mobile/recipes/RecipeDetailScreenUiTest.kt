package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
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
            "Lencsefőzelék fasírttal", "Főzelék", "Hús", "500 g", "Lencse",
            "2 db", "Tojás", "Első sor\nMásodik sor",
        )
        texts.forEach { onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        val tops = listOf("Főzelék", "Lencse", "Tojás", "Első sor\nMásodik sor")
            .map { onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertThat(tops).isEqualTo(tops.sorted())
        onNodeWithText("Hozzávalók").assertDoesNotExist()
        onNode(hasText("500 g") and hasText("Lencse")).assertExists()
        onNodeWithText("Recept törlése").assertDoesNotExist()
        onNodeWithContentDescription("Recept törlése").assertDoesNotExist()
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
    fun recipeWithOnlyAName_showsNothingElse() = runComposeUiTest {
        show(RecipeDetailState(recipe(name = "Bableves")))

        onAllNodes(hasText("", substring = true)).assertCountEquals(1)
        onNodeWithText("Bableves").assertIsDisplayed()
    }

    @Test
    fun longQuantity_canBeReadWithTheLargestText() = runComposeUiTest {
        val quantity = "2 és fél, de inkább "
        val lines = listOf(lentils, IngredientLine(quantity + "3", MeasurementUnit.TABLESPOON, "Paradicsomsűrítmény"))
        show(RecipeDetailState(recipe(ingredients = lines)), fontScale = 2f)

        val texts = onAllNodes(hasText("", substring = true), useUnmergedTree = true).fetchSemanticsNodes()
        texts.forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            checkNotNull(node.config[SemanticsActions.GetTextLayoutResult].action).invoke(layouts).let { assertThat(it).isTrue() }
            val layout = layouts.single()
            // Every line is within the text's own bounds.
            assertThat(layout.multiParagraph.height).isLessThanOrEqualTo(layout.size.height + 1f)
            repeat(layout.lineCount) { assertThat(layout.getLineRight(it)).isLessThanOrEqualTo(layout.size.width + 1f) }
        }
        val names = listOf("Lencse", "Paradicsomsűrítmény")
            .map { onNodeWithText(it, useUnmergedTree = true).getUnclippedBoundsInRoot().left }
        assertThat(names[0]).isEqualTo(names[1])
    }

    @Test
    fun linkOnItsOwnLine_isInTheText_andOpens() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "Anya receptje\nstreetkitchen.hu/rantott-hal")))

        onNodeWithText("Anya receptje\nstreetkitchen.hu/rantott-hal").assertIsDisplayed().performFirstLinkClick()

        assertThat(openedUrls).containsExactly("https://streetkitchen.hu/rantott-hal")
    }

    @Test
    fun linkInASentence_opensFromTheText() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "Innen: https://example.com/lecso", ingredients = listOf(lentils))))

        onNodeWithText("Innen: https://example.com/lecso").performFirstLinkClick()

        assertThat(openedUrls).containsExactly("https://example.com/lecso")
    }

    @Test
    fun phoneWithoutABrowser_ignoresTheTap() = runComposeUiTest {
        show(RecipeDetailState(recipe(description = "a.hu/1"))) { throw IllegalArgumentException("Can't open $it.") }

        onNodeWithText("a.hu/1").performFirstLinkClick()

        onNodeWithText("a.hu/1").assertIsDisplayed()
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

    private fun ComposeUiTest.show(
        initial: RecipeDetailState,
        fontScale: Float = 1f,
        onOpenUri: (String) -> Unit = { openedUrls += it },
    ) {
        state = initial
        val uriHandler = object : UriHandler {
            override fun openUri(uri: String) = onOpenUri(uri)
        }
        setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalUriHandler provides uriHandler, LocalDensity provides density) {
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
}
