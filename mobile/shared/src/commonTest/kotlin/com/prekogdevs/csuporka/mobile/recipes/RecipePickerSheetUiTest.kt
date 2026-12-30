package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class RecipePickerSheetUiTest {

    private var state by mutableStateOf(RecipeListState())
    private val chosen = mutableListOf<RecipeSummary>()
    private var retries = 0

    @Test
    fun list_showsTheDayTheQuestionAndEveryRecipe() = runComposeUiTest {
        show(RecipeListState(sampleRecipes.map { RecipeSummary(it.id, it.name, it.categories) }))

        sampleRecipes.forEach {
            onNode(hasScrollToNodeAction()).performScrollToNode(hasText(it.name))
            onNodeWithText(it.name).assertIsDisplayed()
        }
        onNodeWithText(DATE).assertIsDisplayed()
        onNodeWithText("Mit főzzünk?").assertIsDisplayed()
        searchField().assertIsDisplayed()
    }

    @Test
    fun tappingARecipe_choosesIt() = runComposeUiTest {
        val recipes = summaries("Bableves", "Rakott krumpli")
        show(RecipeListState(recipes))

        onNodeWithText("Rakott krumpli").performClick()

        assertThat(chosen).containsExactly(recipes[1])
    }

    @Test
    fun row_showsEveryCategory() = runComposeUiTest {
        val fish = RecipeSummary(recipeId(1), "Rántott hal", setOf(Category.POTATO, Category.FISH))
        show(RecipeListState(listOf(fish)))

        onNode(hasText("Rántott hal") and hasText("Hal") and hasText("Krumpli")).assertIsDisplayed()
    }

    @Test
    fun typing_filtersTheList() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves", "Töltött paprika")))

        searchField().performTextInput("toltott")

        onNodeWithText("Töltött paprika").assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    @Test
    fun nothingFound_saysSoAndKeepsTheText() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves")))

        searchField().performTextInput("pizza")

        onNodeWithText("Nincs ilyen recept").assertIsDisplayed()
        searchField().assert(hasText("pizza"))
    }

    @Test
    fun card_keepsItsHeightWhileSearching() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves", "Lecsó", "Töltött paprika")), isCard = true)
        val before = onNodeWithTag(PICKER).getUnclippedBoundsInRoot()

        searchField().performTextInput("toltott")

        assertThat(onNodeWithTag(PICKER).getUnclippedBoundsInRoot()).isEqualTo(before)
    }

    @Test
    fun withoutAList_showsLoading_failureWithRetry_orThatThereAreNoRecipes() = runComposeUiTest {
        show(RecipeListState())
        onNodeWithText("Betöltjük a recepteket…").assertIsDisplayed()

        state = RecipeListState(error = DataError.NoConnection)
        onNodeWithText("Most nem érjük el a recepteket").assertIsDisplayed()
        onNodeWithText("Újrapróbálás").performClick()
        assertThat(retries).isEqualTo(1)

        state = RecipeListState(recipes = emptyList())
        onNodeWithText("Még nincsenek receptek").assertIsDisplayed()
        onNodeWithText("Első recept hozzáadása").assertDoesNotExist()
        searchField().assertDoesNotExist()
    }

    @Test
    fun failedReload_keepsTheListAndSaysSo() = runComposeUiTest {
        show(RecipeListState(summaries("Bableves"), error = DataError.Server))

        onNodeWithText("Nem sikerült frissíteni a recepteket.").assertIsDisplayed()
        onNodeWithText("Bableves").assertIsDisplayed()
    }

    @Test
    fun openingAgain_loadsAgainWithAnEmptySearch() = runComposeUiTest {
        val repository = FakeRecipeRepository().apply { recipes = Result.Success(summaries("Bableves", "Lecsó")) }
        val viewModel = RecipeListViewModel(repository)
        var isOpen by mutableStateOf(true)
        setContent {
            CsuporkaTheme(darkTheme = false) {
                if (isOpen) {
                    RecipePickerSheet(DATE, onChoose = {}, onDismiss = {}, viewModel = viewModel)
                }
            }
        }
        waitForIdle()
        searchField().performTextInput("bab")
        onNodeWithText("Lecsó").assertDoesNotExist()

        isOpen = false
        waitForIdle()
        onNodeWithText("Bableves").assertDoesNotExist()
        isOpen = true
        waitForIdle()

        onNodeWithText("Lecsó").assertIsDisplayed()
        assertThat(repository.listCalls).isEqualTo(2)
    }

    private fun ComposeUiTest.show(initial: RecipeListState, isCard: Boolean = false) {
        state = initial
        setContent {
            CsuporkaTheme(darkTheme = false) {
                Box(Modifier.requiredSize(393.dp, 600.dp)) {
                    // As in AppSheet, where the card's window has already made room for the keyboard.
                    val insets = if (isCard) Modifier.consumeWindowInsets(WindowInsets.safeDrawing) else Modifier
                    Box(insets.testTag(PICKER)) {
                        RecipePickerContent(
                            state = state,
                            date = DATE,
                            onRetryClick = { retries++ },
                            onChoose = { chosen += it },
                            isCard = isCard,
                        )
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.searchField() = onNodeWithContentDescription(string(Res.string.recipes_search))

    private companion object {
        const val DATE = "Szerda, december 9."
        const val PICKER = "picker"
    }
}
