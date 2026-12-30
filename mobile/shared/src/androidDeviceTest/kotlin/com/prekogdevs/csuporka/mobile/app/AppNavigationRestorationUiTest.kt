package com.prekogdevs.csuporka.mobile.app

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.StateRestorationTester
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import com.prekogdevs.csuporka.mobile.auth.FakeProviderSignIn
import com.prekogdevs.csuporka.mobile.auth.ProviderSignIn
import com.prekogdevs.csuporka.mobile.notifications.notificationAccess
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/**
 * Android only: Compose Multiplatform 1.13.0 does not implement [StateRestorationTester] on iOS,
 * where a rotation does not recreate the screen anyway.
 */
@OptIn(ExperimentalTestApi::class)
class AppNavigationRestorationUiTest {

    private lateinit var navController: NavHostController

    @BeforeTest
    fun setUp() {
        startKoin { modules(appModules + notificationAccess() + module { single<ProviderSignIn> { FakeProviderSignIn() } }) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun stateRestoration_keepsTheSelectedTabAndTheOpenSubScreen() = runComposeUiTest {
        val restorationTester = StateRestorationTester(this)
        restorationTester.setContent {
            ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = { navController = it })
        }
        openSubScreen { navController }
        tab(TopLevelTab.SHOPPING).performClick()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()

        restorationTester.emulateSaveAndRestore()

        tab(TopLevelTab.SHOPPING).assertIsSelected()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()
        tab(TopLevelTab.PLANNER).performClick()
        onNodeWithText(SUB_SCREEN_TEXT).assertIsDisplayed()
    }

    @Test
    fun stateRestoration_keepsTheSessionAndTheTab() = runComposeUiTest {
        val restorationTester = StateRestorationTester(this)
        restorationTester.setContent { App() }
        // Signs in, so that a sign-out before the session is part of the test.
        onNodeWithText("Folytatás Google-fiókkal").performScrollTo().performClick()
        tab(TopLevelTab.SHOPPING).performClick()

        restorationTester.emulateSaveAndRestore()

        tab(TopLevelTab.SHOPPING).assertIsSelected()
        firstScreen(TopLevelTab.SHOPPING).assertIsDisplayed()
    }

    @Test
    fun stateRestoration_keepsTheRecipeForm_withTheUnfoldedDescription() = runComposeUiTest {
        val restorationTester = StateRestorationTester(this)
        restorationTester.setContent { ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = {}) }
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Receptek").performScrollTo().performClick()
        onNodeWithContentDescription("Új recept").performClick()
        onNodeWithText("Leírás").performScrollTo().performClick()
        val description = hasContentDescription("Leírás") and hasSetTextAction()
        onNode(description).performTextInput("Babérral")

        restorationTester.emulateSaveAndRestore()

        onNode(description).assert(hasText("Babérral"))
    }
}
