package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isGreaterThanOrEqualTo
import assertk.assertions.isLessThan
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.StateRestoration
import com.prekogdevs.csuporka.mobile.app.TABLET_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.WithFittedWindow
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ShoppingListScreenUiTest {

    private var state by mutableStateOf(ShoppingListState())
    private val actions = mutableListOf<ShoppingListAction>()
    private val openedLinks = mutableListOf<String>()
    private var plannerOpened = 0

    private val stew = shoppingRecipe(1, "Lencsefőzelék fasírttal", 5)
    private val fish = shoppingRecipe(2, "Rántott hal krumplipürével", 6, 7, description = "Anya receptje.\nstreetkitchen.hu/hal")

    @Test
    fun sameIngredientOfTwoRecipes_isOneRow_andATapChecksBoth() = runComposeUiTest {
        show(shoppingList(listOf(stew, fish), recipeItem(1, "Tejföl"), recipeItem(2, "tejföl", recipe = 2, quantity = "400")))

        item("Tejföl").assert(hasText("500 g + 400 g")).assertIsOff().performClick()

        assertThat(actions).containsExactly(
            ShoppingListAction.OnCheckedChange(listOf(shoppingItemId(1), shoppingItemId(2)), true),
        )
    }

    @Test
    fun checkedItems_areFoldedWithTheirNumber_untilTheUserOpensThem() = runComposeUiTest {
        show(shoppingList(listOf(stew), recipeItem(1, "Lencse"), recipeItem(2, "Zsemle", checked = true)))

        item("Lencse").assertIsOff()
        onNodeWithText("Zsemle").assertDoesNotExist()
        part("Kipipálva").assert(hasText("1")).assert(isFolded).performClick()

        part("Kipipálva").assert(isOpen)
        item("Zsemle").assertIsOn().performClick()
        assertThat(actions).containsExactly(ShoppingListAction.OnCheckedChange(listOf(shoppingItemId(2)), false))

        part("Kipipálva").performClick()
        onNodeWithText("Zsemle").assertDoesNotExist()
    }

    @Test
    fun withoutCheckedItems_thereIsNoPartForThem() = runComposeUiTest {
        show(shoppingList(listOf(stew), recipeItem(1, "Lencse")))

        onNodeWithText("Kipipálva").assertDoesNotExist()
    }

    @Test
    fun whenEverythingIsChecked_thePartIsOpen_unlessTheUserFoldsIt() = runComposeUiTest {
        show(shoppingList(emptyList(), manualItem(1, "Tej"), manualItem(2, "Só", checked = true)))
        part("Kipipálva").assert(isFolded)

        state = ShoppingListState(shoppingList(emptyList(), manualItem(1, "Tej", checked = true)))
        item("Tej").assertIsOn()
        part("Kipipálva").assert(isOpen).performClick()

        part("Kipipálva").assert(isFolded)
        onNodeWithText("Tej").assertDoesNotExist()
    }

    @Test
    fun whatIsOpen_staysOpen_whenTheUserComesBack() = runComposeUiTest {
        val restoration = StateRestoration()
        state = ShoppingListState(
            shoppingList(listOf(stew), recipeItem(1, "Lencse"), recipeItem(2, "Zsemle", checked = true)),
        )
        setContent {
            CsuporkaTheme(darkTheme = false) {
                restoration.Content { ShoppingListScreen(state, onAction = {}, onOpenPlanner = {}) }
            }
        }
        part("Kipipálva").performClick()
        part(stew.name).performClick()

        restoration.isShown = false
        waitForIdle()
        onNodeWithText("Bevásárlólista").assertDoesNotExist()
        restoration.isShown = true

        part("Kipipálva").assert(isOpen)
        part(stew.name).assert(isOpen)
    }

    @Test
    fun recipe_saysHowMuchIsBought_andItsIngredientsCanBeCheckedOneByOne() = runComposeUiTest {
        show(
            shoppingList(
                listOf(stew, fish),
                recipeItem(1, "Tejföl"),
                recipeItem(2, "Zsemle", checked = true),
                recipeItem(3, "Tejföl", recipe = 2),
            ),
        )
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Receptek szerint"))
        onNodeWithText("Receptek szerint").assertIsDisplayed()

        part(stew.name).assert(hasText("1/2 megvan")).assert(isFolded).performClick()

        val ownSourCream = hasText("Tejföl") and hasText("500 g") and isToggleable()
        onNode(hasScrollToNodeAction()).performScrollToNode(ownSourCream)
        onNode(ownSourCream).performClick()
        assertThat(actions).containsExactly(ShoppingListAction.OnCheckedChange(listOf(shoppingItemId(1)), true))
        item("Zsemle").assertIsOn()
    }

    @Test
    fun recipeWithoutIngredients_showsItsDescriptionAndOpensItsLink() = runComposeUiTest {
        show(shoppingList(listOf(fish)))
        onNodeWithText("Nincs hozzávalólista. Anya receptje.").assertDoesNotExist()

        part(fish.name).assert(hasText("link")).performClick()
        onNodeWithText("Nincs hozzávalólista. Anya receptje.").performScrollTo().assertIsDisplayed().performClick()

        assertThat(openedLinks).containsExactly("https://streetkitchen.hu/hal")
    }

    @Test
    fun recipeWithoutIngredientsAndLink_saysOnlyWhenOpenThatItHasNone() = runComposeUiTest {
        show(shoppingList(listOf(stew)))

        part(stew.name).assertTextEquals(stew.name).performClick()

        onNodeWithText("Nincs hozzávalólista.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun checkedManualItems_canBeRemovedAtTheEndOfTheirPart() = runComposeUiTest {
        show(shoppingList(emptyList(), manualItem(1, "Tej", checked = true), manualItem(2, "WC-papír")))
        onNodeWithText(REMOVE).assertDoesNotExist()

        part("Kipipálva").performClick()
        onNodeWithText(REMOVE).performScrollTo().performClick()

        assertThat(actions).containsExactly(ShoppingListAction.OnRemoveCheckedClick)
    }

    @Test
    fun checkedIngredient_doesNotOfferRemoval() = runComposeUiTest {
        show(shoppingList(listOf(stew), manualItem(1, "Tej"), recipeItem(2, "Lencse", checked = true)))

        part("Kipipálva").performClick()

        item("Lencse").assertIsOn()
        onNodeWithText(REMOVE).assertDoesNotExist()
    }

    @Test
    fun longQuantity_standsBelowTheName_andAShortOneBesideIt() = runComposeUiTest {
        val eggs = Array(8) { recipeItem(10 + it, "Tojás", recipe = it + 1) }
        val recipes = List(8) { shoppingRecipe(it + 1, "Recept $it", 5) }
        setContent {
            WithFittedWindow(NARROW_WIDTH_DP) {
                CsuporkaTheme(darkTheme = false) {
                    ShoppingListScreen(
                        ShoppingListState(shoppingList(recipes, recipeItem(1, "Liszt"), *eggs)),
                        onAction = {},
                        onOpenPlanner = {},
                    )
                }
            }
        }
        fun bounds(text: String) = onNode(hasTextExactly(text), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

        assertThat(bounds("500 g").left).isGreaterThan(bounds("Liszt").right)
        val quantities = bounds(List(8) { "500 g" }.joinToString(" + "))
        assertThat(quantities.left).isEqualTo(bounds("Tojás").left)
        assertThat(quantities.top).isGreaterThanOrEqualTo(bounds("Tojás").bottom)
    }

    @Test
    fun emptyList_leadsToThePlanner() = runComposeUiTest {
        show(shoppingList())

        onNodeWithText("Üres a kosár").assertIsDisplayed()
        onNodeWithText("dec.", substring = true).assertDoesNotExist()
        onNodeWithText("Tervező megnyitása").performScrollTo().performClick()

        assertThat(plannerOpened).isEqualTo(1)
    }

    @Test
    fun beforeTheFirstList_nothingCanBeAdded() = runComposeUiTest {
        show(null)
        onNodeWithText("Betöltjük a listát…").assertIsDisplayed()
        onNodeWithContentDescription("Új tétel").assertDoesNotExist()

        state = ShoppingListState(error = DataError.NoConnection)
        onNodeWithText("Most nem érjük el a bevásárlólistát").assertIsDisplayed()
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()

        assertThat(actions).containsExactly(ShoppingListAction.OnRetryClick)
    }

    @Test
    fun failedRefresh_keepsTheListWithAMessage() = runComposeUiTest {
        show(shoppingList(listOf(stew), recipeItem(1, "Lencse")))
        state = state.copy(error = DataError.Timeout)

        onNodeWithText("Nem sikerült frissíteni a listát, lehet, hogy közben változott.").assertIsDisplayed()
        item("Lencse").assertExists()
    }

    @Test
    fun newItem_canBeAddedOnlyWithATextOfAtMost100Characters() = runComposeUiTest {
        show(shoppingList())
        onNodeWithContentDescription("Új tétel").performClick()
        assertThat(actions).containsExactly(ShoppingListAction.OnAddClick)
        actions.clear()

        state = state.copy(isAddSheetOpen = true)
        val add = onNodeWithText("Hozzáadás")
        add.assertIsNotEnabled()
        val field = onNode(hasSetTextAction())
        field.performTextInput("a".repeat(101))
        add.assertIsNotEnabled()
        onNodeWithText("Legfeljebb 100 karakter lehet.").assertExists()

        field.performTextReplacement("2 csomag WC-papír ")
        add.assertIsEnabled().performClick()
        assertThat(actions).containsExactly(ShoppingListAction.OnAddConfirm("2 csomag WC-papír"))

        state = state.copy(isAdding = true)
        add.assertIsNotEnabled()
        state = state.copy(isAdding = false, addError = DataError.LimitReached)
        onNodeWithText("Legfeljebb 100 saját tétel lehet a listán", substring = true).assertExists()
    }

    @Test
    fun wideList_hasTheRecipesBesideIt_andANarrowOneBelowIt() = runComposeUiTest {
        var widthDp by mutableIntStateOf(TABLET_WIDTH_DP)
        state = ShoppingListState(shoppingList(listOf(stew), recipeItem(1, "Lencse"), recipeItem(2, "Só", checked = true)))
        setContent {
            WithFittedWindow(widthDp) {
                CsuporkaTheme(darkTheme = false) { ShoppingListScreen(state, onAction = {}, onOpenPlanner = {}) }
            }
        }
        fun bounds(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

        assertThat(bounds("Receptek szerint").left).isGreaterThan(bounds("Kipipálva").right)
        assertThat(bounds("Receptek szerint").top).isLessThan(bounds("Kipipálva").top)

        widthDp = NARROW_WIDTH_DP
        assertThat(bounds("Receptek szerint").left).isLessThan(bounds("Kipipálva").left)
        assertThat(bounds("Receptek szerint").top).isGreaterThan(bounds("Kipipálva").top)
    }

    @Test
    fun pane_hasATitleButNoButtonForANewItem() = runComposeUiTest {
        state = ShoppingListState(shoppingList(listOf(stew), recipeItem(1, "Lencse")))
        setContent {
            CsuporkaTheme(darkTheme = false) {
                ShoppingListScreen(state, onAction = { actions += it }, onOpenPlanner = {}, isPane = true)
            }
        }
        onNodeWithText("Bevásárlólista").assertIsDisplayed()
        onNodeWithContentDescription("Új tétel").assertDoesNotExist()
        item("Lencse").performClick()
        assertThat(actions).containsExactly(ShoppingListAction.OnCheckedChange(listOf(shoppingItemId(1)), true))
    }

    private fun ComposeUiTest.show(list: ShoppingList?) {
        state = ShoppingListState(list)
        setContent {
            val links = object : UriHandler {
                override fun openUri(uri: String) {
                    openedLinks += uri
                }
            }
            CompositionLocalProvider(LocalUriHandler provides links) {
                CsuporkaTheme(darkTheme = false) {
                    ShoppingListScreen(state, onAction = { actions += it }, onOpenPlanner = { plannerOpened++ })
                }
            }
        }
    }

    /** The row that opens and folds a part of the list, scrolled into view. */
    private fun ComposeUiTest.part(title: String): SemanticsNodeInteraction {
        val row = hasText(title) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        onNode(hasScrollToNodeAction()).performScrollToNode(row)
        return onNode(row)
    }

    private val isOpen = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
    private val isFolded = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)

    /** The row of an item, scrolled into view. */
    private fun ComposeUiTest.item(name: String): SemanticsNodeInteraction {
        val row = hasText(name) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)
        onNode(hasScrollToNodeAction()).performScrollToNode(row)
        return onNode(row)
    }

    private companion object {
        const val REMOVE = "Kipipált saját tételek törlése"
    }
}
