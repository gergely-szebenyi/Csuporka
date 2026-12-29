package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RecipeListScreenUiTest {

    private var state by mutableStateOf(RecipeListState())
    private val actions = mutableListOf<RecipeListAction>()
    private val opened = mutableListOf<RecipeId>()

    private var addClicks = 0

    @Test
    fun addButton_isInTheTopBar_andOnAnEmptyCollectionBelowTheText() = runComposeUiTest {
        show(RecipeListState())
        onNodeWithText("Új recept").assertDoesNotExist()

        state = RecipeListState(recipes = summaries("Bableves"))
        onNodeWithText("Új recept").performClick()
        onNodeWithText("Első recept hozzáadása").assertDoesNotExist()

        state = RecipeListState(recipes = emptyList())
        onNodeWithText("Új recept").assertDoesNotExist()
        onNodeWithText("Első recept hozzáadása").performClick()
        assertThat(addClicks).isEqualTo(2)
    }

    @Test
    fun list_showsTheCountAndEveryNameInTheOrderReceived() = runComposeUiTest {
        val recipes = sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) }.reversed()
        show(RecipeListState(recipes))

        onNodeWithText("14 recept a háztartásban").assertIsDisplayed()
        recipes.forEach { scrollTo(it.name) }
        val names = recipes.map { it.name }
        // The list keeps a few rows that scrolled away, with the place they had last.
        val shown = onAllNodes(hasText("", substring = true)).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced }
            .sortedBy { it.positionInRoot.y }
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }
            .filter { it in names }
        assertThat(shown).isEqualTo(names.filter { it in shown })
    }

    @Test
    fun rowsWithTheSameName_openTheirOwnRecipe() = runComposeUiTest {
        show(RecipeListState(summaries("Gulyásleves", "Gulyásleves")))

        onAllNodesWithText("Gulyásleves")[1].performClick()
        onAllNodesWithText("Gulyásleves")[0].performClick()

        assertThat(opened).containsExactly(recipeId(2), recipeId(1))
    }

    @Test
    fun row_isOneButtonWithOnlyTheName() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves")))

        val config = onNodeWithText("Bableves").fetchSemanticsNode().config

        assertThat(config.getOrNull(SemanticsProperties.Role)).isEqualTo(Role.Button)
        assertThat(config.getOrNull(SemanticsProperties.Text)?.map { it.text }).isEqualTo(listOf("Bableves"))
    }

    @Test
    fun onlyTheFirstRecipeOfALetter_showsIt() = runComposeUiTest {
        show(RecipeListState(summaries("3 perces tészta", "Áfonyás muffin", "Almás pite", "Cukkini", "Csirke")))

        listOf("#", "A", "C", "Cs").forEach { onAllNodesWithText(it).assertCountEquals(1) }
        val letter = onNodeWithText("A").fetchSemanticsNode().boundsInRoot.center.y
        val row = onNodeWithText("Áfonyás muffin").fetchSemanticsNode().boundsInRoot
        assertThat(letter in row.top..row.bottom).isEqualTo(true)
    }

    @Test
    fun typing_filtersTheList() = runComposeUiTest {
        show(RecipeListState(summaries("Paprikás csirke nokedlivel", "Töltött paprika")))

        searchField().performTextInput("toltott")

        onNodeWithText("Töltött paprika").assertIsDisplayed()
        onNodeWithText("Paprikás csirke nokedlivel").assertDoesNotExist()
        onNodeWithText("2 recept a háztartásban").assertIsDisplayed()
    }

    @Test
    fun nothingFound_saysSoAndKeepsTheText() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves")))

        searchField().performTextInput("pizza")

        onNodeWithText("Nincs ilyen recept").assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
        searchField().assert(hasText("pizza"))
    }

    @Test
    fun noRecipes_showsTheEmptyStateWithoutSearchAndCount() = runComposeUiTest {
        show(RecipeListState(emptyList()))

        onNodeWithText("Még nincsenek receptek").assertIsDisplayed()
        searchField().assertDoesNotExist()
        onNodeWithText("recept a háztartásban", substring = true).assertDoesNotExist()
    }

    @Test
    fun beforeTheFirstAnswer_showsTheLoadingState() = runComposeUiTest {
        show(RecipeListState())

        onNodeWithText("Betöltjük a recepteket…").assertIsDisplayed()
    }

    @Test
    fun missingConnectionOrTimeout_isBlamedOnTheConnection_andCanBeTriedAgain() = runComposeUiTest {
        show(RecipeListState(error = DataError.NoConnection))
        onNodeWithText("Most nem érjük el a recepteket").assertIsDisplayed()
        onNodeWithText(CONNECTION).assertIsDisplayed()

        state = RecipeListState(error = DataError.Timeout)
        onNodeWithText(CONNECTION).assertIsDisplayed()

        onNodeWithText("Újrapróbálás").performClick()
        assertThat(actions).containsExactly(RecipeListAction.OnRetryClick)
    }

    @Test
    fun otherFailure_doesNotMentionTheConnection() = runComposeUiTest {
        show(RecipeListState(error = DataError.Server))

        onNodeWithText("Valami hiba történt. Próbáld meg egy kicsit később.").assertIsDisplayed()
        onNodeWithText("internetkapcsolat", substring = true).assertDoesNotExist()
    }

    @Test
    fun failedReload_keepsTheListAndSaysSo() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves"), error = DataError.NoConnection))

        onNodeWithText("Nem sikerült frissíteni a recepteket.").assertIsDisplayed()
        onNodeWithText("Bableves").assertIsDisplayed()

        state = RecipeListState(summaries("Bableves"))
        onNodeWithText("Nem sikerült frissíteni a recepteket.").assertDoesNotExist()
    }

    private fun ComposeUiTest.show(initial: RecipeListState) {
        state = initial
        setContent {
            CsuporkaTheme(darkTheme = false) {
                RecipeListScreen(
                    state = state,
                    onAction = { actions += it },
                    onBackClick = {},
                    onAddClick = { addClicks++ },
                    onRecipeClick = { opened += it },
                )
            }
        }
    }

    private fun ComposeUiTest.searchField() = onNodeWithContentDescription(string(Res.string.recipes_search))

    private fun ComposeUiTest.scrollTo(text: String) {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        onNodeWithText(text).assertIsDisplayed()
    }

    private companion object {
        const val CONNECTION = "Úgy tűnik, nincs internetkapcsolat. Ha újra van, próbáld meg még egyszer."
    }
}
