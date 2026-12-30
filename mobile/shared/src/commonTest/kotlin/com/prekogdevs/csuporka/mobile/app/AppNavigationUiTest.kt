package com.prekogdevs.csuporka.mobile.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import com.prekogdevs.csuporka.mobile.designsystem.theme.LightColors
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

@OptIn(ExperimentalTestApi::class)
class AppNavigationUiTest {

    private lateinit var navController: NavHostController

    @BeforeTest
    fun setUp() {
        startKoin { modules(appModules) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun launch_selectsTervezoAndShowsThePlanner() = runComposeUiTest {
        setShell()

        tab(TopLevelTab.PLANNER).assertIsSelected()
        tab(TopLevelTab.SHOPPING).assertIsNotSelected()
        tab(TopLevelTab.PROFILE).assertIsNotSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }

    @Test
    fun selectingEachTab_showsItsFirstScreen() = runComposeUiTest {
        setShell()

        for (selected in listOf(TopLevelTab.SHOPPING, TopLevelTab.PROFILE, TopLevelTab.PLANNER)) {
            tab(selected).performClick()

            tab(selected).assertIsSelected()
            firstScreen(selected).assertIsDisplayed()
            TopLevelTab.entries.filter { it != selected }.forEach { other ->
                tab(other).assertIsNotSelected()
                onAllNodes(isFirstScreen(other)).assertCountEquals(0)
            }
        }
    }

    @Test
    fun eachTab_showsItsIconAboveTheLabel_andAnnouncesOnlyTheLabelAsATab() = runComposeUiTest {
        setShell()

        TopLevelTab.entries.forEach { tab ->
            val label = string(tab.label)
            val config = tab(tab).fetchSemanticsNode().config
            assertEquals(listOf(label), config.getOrNull(SemanticsProperties.Text)?.map { it.text })
            assertNull(config.getOrNull(SemanticsProperties.ContentDescription), "$tab has an icon name.")
            assertEquals(Role.Tab, config.getOrNull(SemanticsProperties.Role))

            // Tervező (selected at launch) draws the pot's circle; the others their icon in the muted ink.
            val iconColor = if (tab.icon == null) LightColors.potContainer else LightColors.onSurfaceVariant
            assertTrue(pixelsAboveLabel(tab, iconColor) > 0, "$tab shows no icon above its label.")
        }
    }

    @Test
    fun narrowWindow_showsBottomBar_andWideWindow_showsRail_keepingTheSelectedTab() = runComposeUiTest {
        var widthDp by mutableIntStateOf(NARROW_WIDTH_DP)
        setShell(widthDp = { widthDp })

        onAllNodes(isSelectable()).assertCountEquals(TopLevelTab.entries.size)
        assertBarOrder()

        tab(TopLevelTab.PROFILE).performClick()
        widthDp = WIDE_WIDTH_DP

        onAllNodes(isSelectable()).assertCountEquals(TopLevelTab.entries.size)
        assertRailOrder()
        tab(TopLevelTab.PROFILE).assertIsSelected()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    @Test
    fun wideWindow_showsRail() = runComposeUiTest {
        setShell(widthDp = { TABLET_WIDTH_DP })

        onAllNodes(isSelectable()).assertCountEquals(TopLevelTab.entries.size)
        assertRailOrder()
    }

    @Test
    fun reselectingTheSelectedTabAtItsRoot_changesNothing() = runComposeUiTest {
        setShell()
        val entryBefore = runOnIdle { navController.currentBackStackEntry?.id }

        tab(TopLevelTab.PLANNER).performClick()

        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        assertEquals(entryBefore, runOnIdle { navController.currentBackStackEntry?.id })
    }

    @Test
    fun reselectingTheSelectedTabOnASubScreen_returnsToItsRoot() = runComposeUiTest {
        setShell()
        openSubScreen()

        tab(TopLevelTab.PLANNER).performClick()

        onAllNodesWithText(SUB_SCREEN_TEXT).assertCountEquals(0)
        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }

    @Test
    fun returningToATab_showsTheSubScreenItWasLeftOn() = runComposeUiTest {
        setShell()
        openSubScreen()

        tab(TopLevelTab.PROFILE).performClick()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
        onAllNodesWithText(SUB_SCREEN_TEXT).assertCountEquals(0)

        tab(TopLevelTab.PLANNER).performClick()

        onNodeWithText(SUB_SCREEN_TEXT).assertIsDisplayed()
        tab(TopLevelTab.PLANNER).assertIsSelected()
    }

    @Test
    fun backAtTheRootOfProfil_selectsTervezo() = runComposeUiTest {
        setShell()
        tab(TopLevelTab.PROFILE).performClick()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()

        // The action the Android system back button triggers.
        val popped = runOnIdle { navController.popBackStack() }

        assertTrue(popped, "Back at the root of Profil left the app instead of returning to Tervező.")
        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }

    private fun ComposeUiTest.setShell(widthDp: () -> Int = { NARROW_WIDTH_DP }) {
        setContent { ShellContent(widthDp = widthDp(), onNavController = { navController = it }) }
    }

    /** The library's own transitions keep both screens on top of each other for half a second or more. */
    @Test
    fun selectingATab_leavesOnlyItsScreen_inAFifthOfASecond() = runComposeUiTest {
        setShell()
        waitForIdle()
        mainClock.autoAdvance = false

        tab(TopLevelTab.PROFILE).performClick()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(200)

        onAllNodes(isFirstScreen(TopLevelTab.PLANNER)).assertCountEquals(0)
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }

    private fun ComposeUiTest.openSubScreen() = openSubScreen { navController }

    /** One row, left to right in [TopLevelTab.BAR_ORDER], below the content. */
    private fun ComposeUiTest.assertBarOrder() {
        val bounds = TopLevelTab.BAR_ORDER.map { tab(it).fetchSemanticsNode().boundsInRoot }
        assertTrue(bounds.all { it.top == bounds.first().top }, "The tabs are not in one row: $bounds")
        assertEquals(bounds.sortedBy { it.left }, bounds, "The bar order is not ${TopLevelTab.BAR_ORDER}.")
        val content = firstScreen(TopLevelTab.entries.first { isShown(it) }).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds.first().top > content.bottom, "The tabs are not below the content.")
    }

    /** One column, top to bottom in [TopLevelTab.RAIL_ORDER], left of the content. */
    private fun ComposeUiTest.assertRailOrder() {
        val bounds = TopLevelTab.RAIL_ORDER.map { tab(it).fetchSemanticsNode().boundsInRoot }
        assertTrue(bounds.all { it.left == bounds.first().left }, "The tabs are not in one column: $bounds")
        assertEquals(bounds.sortedBy { it.top }, bounds, "The rail order is not ${TopLevelTab.RAIL_ORDER}.")
        val content = firstScreen(TopLevelTab.entries.first { isShown(it) }).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds.first().right <= content.left, "The tabs are not left of the content.")
    }

    /** How many pixels of the tab item, above its label, are exactly [color]. */
    private fun ComposeUiTest.pixelsAboveLabel(tab: TopLevelTab, color: Color): Int {
        val item = tab(tab).fetchSemanticsNode().boundsInRoot
        val label = onNode(hasText(string(tab.label)) and hasAnyAncestor(isSelectable()), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val pixels = tab(tab).captureToImage().toPixelMap()
        val rows = (label.top - item.top).toInt().coerceIn(0, pixels.height)
        return (0 until rows).sumOf { y -> (0 until pixels.width).count { x -> pixels[x, y] == color } }
    }

    private fun ComposeUiTest.isShown(tab: TopLevelTab): Boolean =
        onAllNodes(isFirstScreen(tab)).fetchSemanticsNodes().isNotEmpty()
}
