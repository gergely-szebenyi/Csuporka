package com.prekogdevs.csuporka.mobile.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.StateRestorationTester
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import kotlin.test.Test

/**
 * Android only: Compose Multiplatform 1.13.0 does not implement [StateRestorationTester] on iOS,
 * where a rotation does not recreate the screen anyway.
 */
@OptIn(ExperimentalTestApi::class)
class AppNavigationRestorationUiTest {

    private lateinit var navController: NavHostController

    @Test
    fun stateRestoration_keepsTheSelectedTabAndTheOpenSubScreen() = runComposeUiTest {
        val restorationTester = StateRestorationTester(this)
        restorationTester.setContent {
            ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = { navController = it })
        }
        openSubScreen { navController }
        tab(TopLevelTab.SHOPPING).performClick()
        placeholder(TopLevelTab.SHOPPING).assertIsDisplayed()

        restorationTester.emulateSaveAndRestore()

        tab(TopLevelTab.SHOPPING).assertIsSelected()
        placeholder(TopLevelTab.SHOPPING).assertIsDisplayed()
        tab(TopLevelTab.PLANNER).performClick()
        onNodeWithText(SUB_SCREEN_TEXT).assertIsDisplayed()
    }
}
