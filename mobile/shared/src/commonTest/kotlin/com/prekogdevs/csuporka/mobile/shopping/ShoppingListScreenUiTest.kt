package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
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
    fun recipe_hasItsDaysAndItems_andATapReportsTheNewCheckMark() = runComposeUiTest {
        show(shoppingList(listOf(stew), recipeItem(1, "Lencse"), recipeItem(2, "Zsemle", checked = true)))

        onNodeWithText("dec. 5–11., a tervből").assertIsDisplayed()
        onNodeWithText("Lencsefőzelék fasírttal").assertIsDisplayed()
        onNodeWithContentDescription("Szombat").assertIsDisplayed()
        item("Zsemle").assertIsOn()
        item("Lencse").assertIsOff().performClick()

        assertThat(actions).containsExactly(ShoppingListAction.OnCheckedChange(shoppingItemId(1), true))
    }

    @Test
    fun recipeWithoutIngredients_showsItsDescriptionAndOpensItsLink() = runComposeUiTest {
        show(shoppingList(listOf(fish)))

        onNodeWithContentDescription("Vasárnap, Hétfő").assertIsDisplayed()
        onNodeWithText("Nincs hozzávalólista. Anya receptje.").assertIsDisplayed().performClick()

        assertThat(openedLinks).containsExactly("https://streetkitchen.hu/hal")
    }

    @Test
    fun recipeWithoutIngredientsAndDescription_saysThatItHasNone() = runComposeUiTest {
        show(shoppingList(listOf(stew)))

        onNodeWithText("Nincs hozzávalólista.").assertIsDisplayed()
    }

    @Test
    fun manualItems_areInTheirOwnGroup_andTheCheckedOnesCanBeRemoved() = runComposeUiTest {
        show(shoppingList(emptyList(), manualItem(1, "Tej"), manualItem(2, "WC-papír")))
        onNodeWithText("Saját tételek").assertIsDisplayed()
        onNodeWithText("dec. 5–11.").assertIsDisplayed()
        onNodeWithText("Kipipáltak törlése").assertDoesNotExist()

        state = ShoppingListState(shoppingList(emptyList(), manualItem(1, "Tej", checked = true)))
        onNodeWithText("Kipipáltak törlése").performClick()

        assertThat(actions).containsExactly(ShoppingListAction.OnRemoveCheckedClick)
    }

    @Test
    fun checkedIngredient_doesNotOfferRemoval() = runComposeUiTest {
        show(shoppingList(listOf(stew), manualItem(1, "Tej"), recipeItem(2, "Lencse", checked = true)))

        onNodeWithText("Kipipáltak törlése").assertDoesNotExist()
    }

    @Test
    fun emptyList_leadsToThePlanner() = runComposeUiTest {
        show(shoppingList())

        onNodeWithText("Üres a kosár").assertIsDisplayed()
        onNodeWithText("dec. 5–11.").assertIsDisplayed()
        onNodeWithText("Tervező megnyitása").performScrollTo().performClick()

        assertThat(plannerOpened).isEqualTo(1)
    }

    @Test
    fun beforeTheFirstList_nothingCanBeAdded() = runComposeUiTest {
        show(null)
        onNodeWithText("Betöltjük a listát…").assertIsDisplayed()
        onNodeWithText("Új tétel").assertDoesNotExist()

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
        onNodeWithText("Új tétel").performClick()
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

    /** The row of an item, scrolled into view. */
    private fun ComposeUiTest.item(name: String): SemanticsNodeInteraction {
        val row = hasText(name) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)
        onNode(hasScrollToNodeAction()).performScrollToNode(row)
        return onNode(row)
    }
}
