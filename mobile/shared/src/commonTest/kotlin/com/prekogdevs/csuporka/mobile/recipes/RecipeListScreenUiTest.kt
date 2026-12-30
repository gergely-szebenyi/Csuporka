package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThanOrEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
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
        onNodeWithContentDescription("Új recept").assertDoesNotExist()

        state = RecipeListState(recipes = summaries("Bableves"))
        onNodeWithContentDescription("Új recept").performClick()
        onNodeWithText("Első recept hozzáadása").assertDoesNotExist()

        state = RecipeListState(recipes = emptyList())
        onNodeWithContentDescription("Új recept").assertDoesNotExist()
        onNodeWithContentDescription("Keresés").assertDoesNotExist()
        onNodeWithText("Első recept hozzáadása").performClick()
        assertThat(addClicks).isEqualTo(2)
    }

    @Test
    fun list_showsEveryNameInTheOrderReceived() = runComposeUiTest {
        val recipes = sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) }.reversed()
        show(RecipeListState(recipes))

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
    fun row_isOneButtonWithTheNameAndEveryCategoryInTheFixedOrder() = runComposeUiTest {
        val fish = RecipeSummary(recipeId(1), "Rántott hal", setOf(Category.POTATO, Category.FISH))
        show(RecipeListState(listOf(fish, RecipeSummary(recipeId(2), "Bableves", emptySet()))))

        fun textsOf(name: String) = onNodeWithText(name).fetchSemanticsNode().config
            .also { assertThat(it.getOrNull(SemanticsProperties.Role)).isEqualTo(Role.Button) }
            .getOrNull(SemanticsProperties.Text)?.map { it.text }
        assertThat(textsOf("Rántott hal")).isEqualTo(listOf("Rántott hal", "Hal", "Krumpli"))
        assertThat(textsOf("Bableves")).isEqualTo(listOf("Bableves"))
    }

    @Test
    fun sixCategories_areAllInTheRow_withTheLargestText() = runComposeUiTest {
        show(RecipeListState(listOf(RecipeSummary(recipeId(1), "Minden", Category.entries.toSet()))), fontScale = 2f)

        val row = onNodeWithText("Minden").getUnclippedBoundsInRoot()
        listOf("Főzelék", "Hús", "Hal", "Rizs", "Krumpli", "Tészta").forEach {
            val name = onNodeWithText(it, useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
            assertThat(name.right).isLessThanOrEqualTo(row.right)
            assertThat(name.bottom).isLessThanOrEqualTo(row.bottom)
        }
    }

    @Test
    fun search_opensWithTheCursor_andClosingItShowsEverythingAgain() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves", "Töltött paprika")))
        searchField().assertDoesNotExist()

        openSearch()
        searchField().assertIsFocused().performTextInput("bab")
        onNodeWithText("Töltött paprika").assertDoesNotExist()
        onNodeWithContentDescription("Új recept").assertDoesNotExist()

        onNodeWithContentDescription("Keresés bezárása").performClick()
        searchField().assertDoesNotExist()
        onNodeWithText("Töltött paprika").assertIsDisplayed()
        onNodeWithContentDescription("Új recept").assertIsDisplayed()

        openSearch()
        onNodeWithText("Töltött paprika").assertIsDisplayed()
    }

    @Test
    fun openSearch_staysInViewWhileTheListScrolls() = runComposeUiTest {
        show(RecipeListState(sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) }))
        openSearch()

        scrollTo(sampleRecipes.last().name)

        searchField().assertIsDisplayed()
    }

    @Test
    fun emptiedCollection_closesTheSearch() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves")))
        openSearch()
        searchField().performTextInput("bab")

        state = RecipeListState(emptyList())
        waitForIdle()
        state = RecipeListState(summaries("Lecsó"))

        onNodeWithText("Lecsó").assertIsDisplayed()
        searchField().assertDoesNotExist()
    }

    @Test
    fun typing_filtersTheList() = runComposeUiTest {
        show(RecipeListState(summaries("Paprikás csirke nokedlivel", "Töltött paprika")))

        openSearch()
        searchField().performTextInput("toltott")

        onNodeWithText("Töltött paprika").assertIsDisplayed()
        onNodeWithText("Paprikás csirke nokedlivel").assertDoesNotExist()
    }

    @Test
    fun nothingFound_saysSoAndKeepsTheText() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves")))

        openSearch()
        searchField().performTextInput("pizza")

        onNodeWithText("Nincs ilyen recept").assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
        searchField().assert(hasText("pizza"))
    }

    @Test
    fun noRecipes_showsTheEmptyStateWithoutSearch() = runComposeUiTest {
        show(RecipeListState(emptyList()))

        onNodeWithText("Még nincsenek receptek").assertIsDisplayed()
        searchField().assertDoesNotExist()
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

    private fun ComposeUiTest.show(initial: RecipeListState, fontScale: Float = 1f) {
        state = initial
        setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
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
    }

    private fun ComposeUiTest.openSearch() {
        onNodeWithContentDescription("Keresés").performClick()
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
