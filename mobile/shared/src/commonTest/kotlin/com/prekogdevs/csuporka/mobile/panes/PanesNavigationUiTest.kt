package com.prekogdevs.csuporka.mobile.panes

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isGreaterThan
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TABLET_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.WithFittedWindow
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.firstScreen
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.notifications.FakeNotificationAccess
import com.prekogdevs.csuporka.mobile.notifications.NotificationPermission
import com.prekogdevs.csuporka.mobile.notifications.notificationAccess
import com.prekogdevs.csuporka.mobile.planner.FakePlanRepository
import com.prekogdevs.csuporka.mobile.planner.PlanRepository
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module

/** Two screens beside each other in the shell, with the app's own Koin modules and samples. */
@OptIn(ExperimentalTestApi::class)
class PanesNavigationUiTest {

    private var widthDp by mutableIntStateOf(TABLET_WIDTH_DP)
    private val systemBack = DirectNavigationEventInput()

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun recipe_opensBesideTheCollection_andAnotherOneTakesItsPlace() = runComposeUiTest {
        openCollection()
        onNodeWithContentDescription(EDIT).assertDoesNotExist()

        onNodeWithText("Bableves").performClick()
        val name = onAllNodesWithText("Bableves").assertCountEquals(2).onLast().fetchSemanticsNode().boundsInRoot
        val search = onNodeWithContentDescription(SEARCH).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertThat(name.left).isGreaterThan(search.right)

        onNodeWithText("Gulyásleves").performClick()
        onAllNodesWithText("Gulyásleves").assertCountEquals(2)
        onAllNodesWithText("Bableves").assertCountEquals(1)

        goBack()
        onNodeWithContentDescription(EDIT).assertDoesNotExist()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        goBack()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    @Test
    fun arrowInTheSecondPane_closesOnlyThat() = runComposeUiTest {
        openCollection()
        onNodeWithText("Bableves").performClick()

        onAllNodesWithContentDescription(BACK).assertCountEquals(2).onLast().performClick()

        onNodeWithContentDescription(EDIT).assertDoesNotExist()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
    }

    @Test
    fun largeText_opensTheRecipeOverTheCollection() = runComposeUiTest {
        openCollection(fontScale = 1.5f)
        onNodeWithText("Bableves").performClick()

        onNodeWithContentDescription(EDIT).assertExists()
        onNodeWithContentDescription(SEARCH).assertDoesNotExist()
    }

    @Test
    fun resizing_keepsTheRecipeOpen() = runComposeUiTest {
        openCollection()
        onNodeWithText("Bableves").performClick()

        widthDp = 500
        onNodeWithContentDescription(SEARCH).assertDoesNotExist()
        onNodeWithContentDescription(EDIT).assertExists()

        widthDp = TABLET_WIDTH_DP
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        onNodeWithContentDescription(EDIT).assertExists()

        goBack()
        onNodeWithContentDescription(EDIT).assertDoesNotExist()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
    }

    @Test
    fun deletedRecipe_closesItsPane_andLeavesTheCollection() = runComposeUiTest {
        openCollection()
        onNodeWithText("Bableves").performClick()

        onNodeWithContentDescription(EDIT).performClick()
        onNodeWithContentDescription("Recept törlése").performClick()
        onNodeWithText("Törlés").performClick()

        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        onNodeWithText("Bableves").assertDoesNotExist()
        onNodeWithContentDescription(EDIT).assertDoesNotExist()
    }

    @Test
    fun editedRecipe_hasItsNewNameInBothPanes() = runComposeUiTest {
        openCollection()
        onNodeWithText("Bableves").performClick()
        onNodeWithContentDescription(EDIT).performClick()

        onNode(hasContentDescription("Név") and hasSetTextAction()).performTextReplacement("Babgulyás")
        onNodeWithContentDescription("Mentés").performClick()

        onAllNodesWithText("Babgulyás").assertCountEquals(2)
        onNodeWithText("Bableves").assertDoesNotExist()
    }

    @Test
    fun openRecipe_staysBesideTheCollection_whenAnotherTabWasVisited() = runComposeUiTest {
        openCollection()
        onNodeWithText("Bableves").performClick()

        tab(TopLevelTab.SHOPPING).performClick()
        tab(TopLevelTab.PROFILE).performClick()

        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
        onNodeWithContentDescription(EDIT).assertExists()
    }

    @Test
    fun plannedRecipe_takesThePlaceOfTheShoppingList_untilItCloses() = runComposeUiTest {
        showShell()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()
        onNodeWithContentDescription("Új tétel").assertDoesNotExist()

        // The planner's list is the first of the two. In a low window the recipe is below its edge.
        val planned = hasContentDescription("Rakott krumpli", substring = true)
        onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(planned)
        onNode(planned).performClick()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        firstScreen(TopLevelTab.SHOPPING).assertDoesNotExist()
        onNodeWithContentDescription(EDIT).assertExists()

        goBack()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()
        onNodeWithContentDescription(EDIT).assertDoesNotExist()
    }

    @Test
    fun plannerWithoutRecipes_standsAloneInTheMiddle() = runComposeUiTest {
        showShell(module { single<PlanRepository> { FakePlanRepository() } })

        val title = firstScreen(TopLevelTab.PLANNER).assertIsDisplayed().fetchSemanticsNode()
        firstScreen(TopLevelTab.SHOPPING).assertDoesNotExist()
        // The page is 600dp wide, in the middle of the 712dp beside the rail.
        val pageStart = title.boundsInRoot.left / title.layoutInfo.density.density - RAIL_WIDTH
        assertThat(pageStart).isBetween(56f, 156f)
    }

    @Test
    fun markBesideThePlanner_isOnTheTabToo() = runComposeUiTest {
        showShell()
        val item = onAllNodes(isToggleable()).onFirst()
        val name = item.fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        item.assertIsOff().performClick()
        onNode(isToggleable() and hasText(name)).assertDoesNotExist()

        tab(TopLevelTab.SHOPPING).performClick()

        onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Kipipálva"))
        onNodeWithText("Kipipálva").performClick()
        val bought = isToggleable() and hasText(name)
        onNode(hasScrollToNodeAction()).performScrollToNode(bought)
        onNode(bought).assertIsOn()
    }

    @Test
    fun notifications_openBesideTheProfile_whichShowsWhatIsSaved() = runComposeUiTest {
        showShell(notificationAccess(FakeNotificationAccess(NotificationPermission.ALLOWED)))
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Értesítések").performScrollTo().performClick()

        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
        onNodeWithText("Emlékeztető üres napokra").assertIsOn().performClick()
        onNodeWithText("Kikapcsolva").assertIsDisplayed()

        widthDp = 500
        firstScreen(TopLevelTab.PROFILE).assertDoesNotExist()
        onNodeWithText("Emlékeztető üres napokra").assertIsOff()

        widthDp = TABLET_WIDTH_DP
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
        goBack()
        onNodeWithText("Emlékeztető üres napokra").assertDoesNotExist()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    private fun ComposeUiTest.showShell(replaced: Module = module {}, fontScale: Float = 1f) {
        startKoin { modules(appModules + replaced) }
        setContent {
            val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
            DisposableEffect(dispatcher) {
                dispatcher.addInput(systemBack)
                onDispose { dispatcher.removeInput(systemBack) }
            }
            WithFittedWindow(widthDp, fontScale) { ShellContent(widthDp, onNavController = {}) }
        }
    }

    private fun ComposeUiTest.openCollection(fontScale: Float = 1f) {
        showShell(fontScale = fontScale)
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Receptek").performScrollTo().performClick()
        onNodeWithContentDescription(SEARCH).assertIsDisplayed()
    }

    /** The system's back, not an arrow on the screen. */
    private fun ComposeUiTest.goBack() {
        runOnIdle { systemBack.backCompleted() }
        waitForIdle()
    }

    private companion object {
        const val SEARCH = "Keresés"
        const val EDIT = "Recept szerkesztése"
        const val BACK = "Vissza"
        const val RAIL_WIDTH = 108f
    }
}
