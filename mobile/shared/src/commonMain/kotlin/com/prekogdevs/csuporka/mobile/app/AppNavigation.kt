package com.prekogdevs.csuporka.mobile.app

import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.window.core.layout.WindowSizeClass
import com.prekogdevs.csuporka.mobile.planner.PlannerGraph
import com.prekogdevs.csuporka.mobile.planner.plannerGraph
import com.prekogdevs.csuporka.mobile.profile.profileGraph
import com.prekogdevs.csuporka.mobile.shopping.shoppingGraph
import org.jetbrains.compose.resources.stringResource

/**
 * The tabs and their screens: a bottom bar below 600dp, a navigation rail from 600dp.
 * [extraDestinations] are added inside the Tervező tab's graph; only tests pass them.
 */
@Composable
internal fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val selectedTab = TopLevelTab.entries.firstOrNull { tab ->
        destination?.hierarchy?.any { it.hasRoute(tab.graph::class) } == true
    }
    val isWide = currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    val tabs = if (isWide) TopLevelTab.RAIL_ORDER else TopLevelTab.BAR_ORDER

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            tabs.forEach { tab ->
                item(
                    selected = tab == selectedTab,
                    onClick = { navController.selectTab(tab, selectedTab) },
                    icon = {},
                    label = { Text(stringResource(tab.label)) },
                )
            }
        },
        modifier = modifier,
        layoutType = if (isWide) NavigationSuiteType.NavigationRail else NavigationSuiteType.NavigationBar,
    ) {
        NavHost(navController = navController, startDestination = PlannerGraph) {
            plannerGraph(extraDestinations)
            shoppingGraph()
            profileGraph()
        }
    }
}

/**
 * Re-selecting the selected tab returns to its first screen. Selecting another tab saves the
 * current tab's screens and restores the other tab's, keeping Tervező at the bottom of the stack.
 */
private fun NavHostController.selectTab(tab: TopLevelTab, selectedTab: TopLevelTab?) {
    if (tab == selectedTab) {
        popBackStack(tab.rootRoute, inclusive = false)
        return
    }
    navigate(tab.graph) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
