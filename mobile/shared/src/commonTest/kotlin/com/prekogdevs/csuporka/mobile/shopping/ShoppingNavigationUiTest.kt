package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.firstScreen
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.pressBelowField
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** Uses the shopping list in the shell, with the app's own Koin modules. */
@OptIn(ExperimentalTestApi::class)
class ShoppingNavigationUiTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun checkMarksManualItemsAndOpenParts_surviveLeavingTheTab() = runComposeUiTest {
        startKoin { modules(appModules) }
        showShoppingTab()
        onNodeWithContentDescription("Új tétel").performClick()
        onNode(hasSetTextAction()).performTextInput("Tej")
        onNodeWithText("Hozzáadás").pressBelowField()
        scrollTo("Tej").assertIsOff().performClick()
        scrollTo("Kipipálva").performClick()
        scrollTo("Tej").assertIsOn()

        tab(TopLevelTab.PLANNER).performClick()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        tab(TopLevelTab.SHOPPING).performClick()

        scrollTo("Tej").assertIsOn()
    }

    @Test
    fun emptyList_opensThePlannerTab() = runComposeUiTest {
        startKoinWith(FakeShoppingListRepository())
        showShoppingTab()

        onNodeWithText("Tervező megnyitása").performScrollTo().performClick()

        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }

    @Test
    fun checkThatCannotBeSaved_isTakenBackWithAToast() = runComposeUiTest {
        startKoinWith(
            FakeShoppingListRepository().apply {
                list = Result.Success(shoppingList(emptyList(), manualItem(1, "Tej")))
                checking = Result.Error(DataError.NoConnection)
            },
        )
        showShoppingTab()

        onNodeWithText("Tej").performClick()

        onNodeWithText("Nem sikerült menteni a pipát. Próbáld újra.").assertIsDisplayed()
        onNodeWithText("Tej").assertIsOff()
    }

    private fun startKoinWith(repository: ShoppingListRepository) {
        startKoin { modules(appModules + module { single { repository } }) }
    }

    private fun ComposeUiTest.scrollTo(text: String): SemanticsNodeInteraction {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        return onNodeWithText(text)
    }

    private fun ComposeUiTest.showShoppingTab() {
        setContent { ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = {}) }
        tab(TopLevelTab.SHOPPING).performClick()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()
    }
}
