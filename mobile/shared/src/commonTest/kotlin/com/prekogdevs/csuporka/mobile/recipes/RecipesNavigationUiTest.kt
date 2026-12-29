package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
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
import com.prekogdevs.csuporka.mobile.app.placeholder
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_back
import com.prekogdevs.csuporka.mobile.resources.recipes_search
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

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
        onNodeWithText(COUNT).assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()

        openRecipe("Bableves")
        onNodeWithText(DELETE).performScrollTo().assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()

        back()
        onNodeWithText(COUNT).assertIsDisplayed()

        back()
        placeholder(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    @Test
    fun searchText_staysWhenComingBackFromARecipe() = runComposeUiTest {
        openCollection()
        searchField().performTextInput("paprika")

        openRecipe("Töltött paprika")
        back()

        searchField().assert(hasText("paprika"))
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    @Test
    fun openRecipe_staysWhenAnotherTabWasVisited() = runComposeUiTest {
        openCollection()
        openRecipe("Bableves")

        tab(TopLevelTab.SHOPPING).performClick()
        tab(TopLevelTab.PROFILE).performClick()

        onNodeWithText(DELETE).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun deletedRecipe_isGoneFromTheCollection() = runComposeUiTest {
        openCollection()
        openRecipe("Bableves")

        onNodeWithText(DELETE).performScrollTo().performClick()
        onNodeWithText("Törlés").performClick()

        onNodeWithText("13 recept a háztartásban").assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    private fun ComposeUiTest.openCollection() {
        setContent { ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = {}) }
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Receptek").performClick()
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
        const val COUNT = "14 recept a háztartásban"
        const val DELETE = "Recept törlése"
    }
}
