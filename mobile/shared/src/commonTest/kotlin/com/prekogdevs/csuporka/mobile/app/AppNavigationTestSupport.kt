package com.prekogdevs.csuporka.mobile.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPaperBackground
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.planner_title
import com.prekogdevs.csuporka.mobile.resources.profile_provider_google
import com.prekogdevs.csuporka.mobile.resources.shopping_title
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

/**
 * [WithWindowWidth], but the content also gets the whole [widthDp] to lay itself out, on a screen of
 * any size: everything is drawn smaller. For tests in which two screens stand beside each other.
 */
@Composable
internal fun WithFittedWindow(widthDp: Int, fontScale: Float = 1f, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = Density(constraints.maxWidth / widthDp.toFloat(), fontScale)
        CompositionLocalProvider(LocalDensity provides density) { WithWindowWidth(widthDp, content) }
    }
}

/** Opens the test sub-screen in the Tervező tab. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.openSubScreen(navController: () -> NavHostController) {
    runOnIdle { navController().navigate(TestSubRoute) }
    onNodeWithText(SUB_SCREEN_TEXT).assertIsDisplayed()
    tab(TopLevelTab.PLANNER).assertIsSelected()
}

/** The tab item, which is selectable, unlike a title with the same text. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.tab(tab: TopLevelTab): SemanticsNodeInteraction =
    onNode(hasText(string(tab.label)) and isSelectable())

/** The first screen of the tab: its title, or in the Profil tab, which has none, the user's sign-in. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.firstScreen(tab: TopLevelTab): SemanticsNodeInteraction = onNode(isFirstScreen(tab))

internal fun isFirstScreen(tab: TopLevelTab): SemanticsMatcher = when (tab) {
    TopLevelTab.PLANNER -> hasText(string(Res.string.planner_title))
    TopLevelTab.SHOPPING -> hasText(string(Res.string.shopping_title))
    TopLevelTab.PROFILE -> hasText(string(Res.string.profile_provider_google))
}

/** The text of a string resource, as the device shows it. */
internal fun string(resource: StringResource): String = runBlocking { getString(resource) }
