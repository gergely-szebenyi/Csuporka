package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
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
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TABLET_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.firstScreen
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_back
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

/** Walks through the shell with the app's own Koin modules, so also with the sample recipes. */
@OptIn(ExperimentalTestApi::class)
class RecipesNavigationUiTest {

    @BeforeTest
    fun setUp() {
        startKoin { modules(appModules) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun backFromARecipe_leadsToTheCollectionAndThenToProfil() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()

        openRecipe("Bableves")
        onNodeWithContentDescription(EDIT).assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()

        back()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()

        back()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    @Test
    fun searchText_staysWhenComingBackFromARecipe() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription(SEARCH).performClick()
        searchField().performTextInput("paprika")

        openRecipe("Töltött paprika")
        back()

        searchField().assert(hasText("paprika")).assertIsNotFocused()
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    @Test
    fun openRecipe_staysWhenAnotherTabWasVisited() = runComposeUiTest {
        openCollection()
        openRecipe("Bableves")

        tab(TopLevelTab.SHOPPING).performClick()
        tab(TopLevelTab.PROFILE).performClick()

        onNodeWithContentDescription(EDIT).assertIsDisplayed()
    }

    @Test
    fun deletedRecipe_isGoneFromTheCollection() = runComposeUiTest {
        openCollection()
        openRecipe("Bableves")

        onNodeWithContentDescription(EDIT).performClick()
        onNodeWithContentDescription(DELETE).performClick()
        onNodeWithText("Törlés").performClick()

        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        onNodeWithText("Brassói aprópecsenye").assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    @Test
    fun newRecipe_isInTheCollection_andTheFormCoversTheTabs() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription("Új recept").performClick()
        tab(TopLevelTab.PROFILE).assertDoesNotExist()

        field("Név").performTextInput("Almás pite")
        onNodeWithContentDescription("Mentés").performClick()

        // Until the form closes, its field has the same text.
        waitUntilExactlyOneExists(hasContentDescription("Új recept"), timeoutMillis = 5_000)
        onNodeWithText("Almás pite").assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()
    }

    @Test
    fun editedRecipe_showsItsNewNameOnItsDetails() = runComposeUiTest {
        openCollection()
        openRecipe("Bableves")
        onNodeWithContentDescription(EDIT).performClick()

        field("Név").performTextReplacement("Babgulyás")
        onNodeWithContentDescription("Mentés").performClick()

        // Until the form closes, its field has the same text.
        waitUntilExactlyOneExists(hasContentDescription(EDIT), timeoutMillis = 5_000)
        onNodeWithText("Babgulyás").assertIsDisplayed()
        back()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        onNodeWithText("Babgulyás").assertIsDisplayed()
    }

    @Test
    fun missingName_getsTheCursor_andNothingIsSaved() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription("Új recept").performClick()

        onNodeWithContentDescription("Mentés").performClick()

        field("Név").assertIsDisplayed().assertIsFocused()
        onNodeWithContentDescription("Mentés").assertIsNotEnabled()
    }

    @Test
    fun changedForm_asksBeforeItCloses() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription("Új recept").performClick()
        field("Név").performTextInput("Almás pite")

        onNodeWithContentDescription("Bezárás").performClick()
        onNodeWithText("Folytatom").performClick()
        field("Név").assert(hasText("Almás pite"))

        onNodeWithContentDescription("Bezárás").performClick()
        onNodeWithText("Elvetem").performClick()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
    }

    @Test
    fun formOnATablet_coversTheRail() = runComposeUiTest {
        openCollection(TABLET_WIDTH_DP)
        onNodeWithContentDescription("Új recept").performClick()
        tab(TopLevelTab.PROFILE).assertDoesNotExist()

        onNodeWithContentDescription("Bezárás").performClick()

        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()
    }

    private fun ComposeUiTest.field(label: String) = onNode(hasContentDescription(label) and hasSetTextAction())

    private fun ComposeUiTest.openCollection(widthDp: Int = NARROW_WIDTH_DP) {
        setContent { ShellContent(widthDp = widthDp, onNavController = {}) }
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Receptek").performScrollTo().performClick()
    }

    private fun ComposeUiTest.openRecipe(name: String) {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(name))
        onNodeWithText(name).performClick()
    }

    private fun ComposeUiTest.back() {
        onNodeWithContentDescription(string(Res.string.designsystem_back)).performClick()
    }

    private fun ComposeUiTest.searchField() = onNodeWithContentDescription(string(Res.string.recipes_search))

    private companion object {
        const val SEARCH = "Keresés"
        const val DELETE = "Recept törlése"
        const val EDIT = "Recept szerkesztése"
    }
}
