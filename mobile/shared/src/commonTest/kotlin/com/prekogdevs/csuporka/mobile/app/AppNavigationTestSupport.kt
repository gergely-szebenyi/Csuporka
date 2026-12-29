package com.prekogdevs.csuporka.mobile.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPaperBackground
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

// Shared by the navigation UI tests in commonTest and androidDeviceTest.

internal const val NARROW_WIDTH_DP = 393
internal const val WIDE_WIDTH_DP = 700
internal const val TABLET_WIDTH_DP = 820
private const val WINDOW_HEIGHT_DP = 800

/** Test-only text: no user sees the test sub-screen. */
internal const val SUB_SCREEN_TEXT = "Test sub-screen"

/** A sub-screen inside the Tervező tab's graph, which only the tests add. */
@Serializable
internal data object TestSubRoute

/**
 * The shell in a window [widthDp] wide, on the paper in the light [CsuporkaTheme] as `App()` shows
 * it, with the test sub-screen in the Tervező tab.
 * [onNavController] receives the shell's controller on every composition.
 */
@Composable
internal fun ShellContent(widthDp: Int, onNavController: (NavHostController) -> Unit) {
    WithWindowWidth(widthDp) {
        CsuporkaTheme(darkTheme = false) {
            val navController = rememberNavController()
            onNavController(navController)
            AppPaperBackground(Modifier.fillMaxSize()) {
                AppNavigation(navController = navController, extraDestinations = { testSubScreen() })
            }
        }
    }
}

private fun NavGraphBuilder.testSubScreen() {
    composable<TestSubRoute> {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(SUB_SCREEN_TEXT)
        }
    }
}

/**
 * Makes [content] see a window [widthDp] wide, as `AppNavigation` and `CsuporkaTheme` read it
 * from `LocalWindowInfo`.
 */
@Composable
internal fun WithWindowWidth(widthDp: Int, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val windowInfo = object : WindowInfo {
        override val isWindowFocused = true
        override val containerDpSize = DpSize(widthDp.dp, WINDOW_HEIGHT_DP.dp)
        override val containerSize = with(density) {
            IntSize(widthDp.dp.roundToPx(), WINDOW_HEIGHT_DP.dp.roundToPx())
        }
    }
    CompositionLocalProvider(LocalWindowInfo provides windowInfo, content = content)
}

/** Opens the test sub-screen in the Tervező tab. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.openSubScreen(navController: () -> NavHostController) {
    runOnIdle { navController().navigate(TestSubRoute) }
    onNodeWithText(SUB_SCREEN_TEXT).assertIsDisplayed()
    tab(TopLevelTab.PLANNER).assertIsSelected()
}

/** The tab item, which is selectable, unlike the placeholder that shows the same label. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.tab(tab: TopLevelTab): SemanticsNodeInteraction =
    onNode(hasText(string(tab.label)) and isSelectable())

/** The placeholder screen's label, which is not selectable, unlike the tab item. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.placeholder(tab: TopLevelTab): SemanticsNodeInteraction =
    onNode(hasText(string(tab.label)) and !isSelectable())

/** The text of a string resource, as the device shows it. */
internal fun string(resource: StringResource): String = runBlocking { getString(resource) }
