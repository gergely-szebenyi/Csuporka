package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.isFirstScreen
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_back
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

/** Opens planned recipes in the shell with the app's own Koin modules, so with the sample week. */
@OptIn(ExperimentalTestApi::class)
class PlannerNavigationUiTest {

    @BeforeTest
    fun setUp() {
        startKoin { modules(appModules) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun plannedRecipe_opensInTervezo_andBackLeadsToTheWeek() = runComposeUiTest {
        setShell()

        openDay("Rakott krumpli")
        onNodeWithText("Recept törlése").performScrollTo().assertIsDisplayed()
        tab(TopLevelTab.PLANNER).assertIsSelected()

        back()
        onNode(isDay("Rakott krumpli")).assertIsDisplayed()
    }

    @Test
    fun deletedRecipe_leadsBackToTheWeek_withoutIt() = runComposeUiTest {
        setShell()
        openDay("Rakott krumpli")

        onNodeWithText("Recept törlése").performScrollTo().performClick()
        onNodeWithText("Törlés").performClick()

        onNode(hasScrollToNodeAction()).assertExists()
        tab(TopLevelTab.PLANNER).assertIsSelected()
        onNode(isDay("Rakott krumpli")).assertDoesNotExist()
        onNode(hasScrollToNodeAction()).performScrollToNode(isDay("Paprikás csirke nokedlivel"))
    }

    @Test
    fun recipesOpenInBothTabs_doNotDisturbEachOther() = runComposeUiTest {
        setShell()
        openDay("Rakott krumpli")

        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Receptek").performClick()
        onNodeWithText("Bableves").performClick()
        onNodeWithText("Recept törlése").performScrollTo().performClick()
        onNodeWithText("Törlés").performClick()
        onNodeWithText("13 recept a háztartásban").assertIsDisplayed()

        tab(TopLevelTab.PLANNER).performClick()
        onNodeWithText("Rakott krumpli").assertIsDisplayed()
        back()
        // The week keeps its place, so on a small screen the title may be scrolled away.
        onNode(hasScrollToNodeAction()).performScrollToNode(isFirstScreen(TopLevelTab.PLANNER))
    }

    private fun ComposeUiTest.setShell() {
        setContent { ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = {}) }
    }

    private fun ComposeUiTest.openDay(recipe: String) {
        onNode(hasScrollToNodeAction()).performScrollToNode(isDay(recipe))
        onNode(isDay(recipe)).performClick()
    }

    private fun isDay(recipe: String) = hasContentDescription(recipe, substring = true)

    private fun ComposeUiTest.back() {
        onNodeWithContentDescription(string(Res.string.designsystem_back)).performClick()
    }
}
