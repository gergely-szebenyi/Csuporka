package com.prekogdevs.csuporka.mobile.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBottomNav
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNavItem
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNavPotItem
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNavRail
import com.prekogdevs.csuporka.mobile.designsystem.component.NavPlacement
import com.prekogdevs.csuporka.mobile.designsystem.component.NavRailWidth
import com.prekogdevs.csuporka.mobile.designsystem.component.hasRoomForPanes
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.notifications.PushMessages
import com.prekogdevs.csuporka.mobile.panes.LocalHasPanes
import com.prekogdevs.csuporka.mobile.planner.PlannerGraph
import com.prekogdevs.csuporka.mobile.planner.plannerGraph
import com.prekogdevs.csuporka.mobile.profile.ScannerRoute
import com.prekogdevs.csuporka.mobile.profile.profileGraph
import com.prekogdevs.csuporka.mobile.recipes.RecipeFormRoute
import com.prekogdevs.csuporka.mobile.recipes.RecipeListRoute
import com.prekogdevs.csuporka.mobile.recipes.recipesScreens
import com.prekogdevs.csuporka.mobile.shopping.ShoppingListPane
import com.prekogdevs.csuporka.mobile.shopping.shoppingGraph
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** From this window width the app shows the Nav Rail instead of the Bottom Nav (D13). */
private val RailFromWidth = 600.dp

/**
 * The tabs and their screens: the Bottom Nav below 600dp, the Nav Rail from 600dp (D13). The
 * screens keep clear of the system bars on every edge that the bar or the rail does not pad (D16).
 * It draws no background, and it needs [com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme] around it.
 * A tap on a reminder, which comes from [push], opens the Tervező tab.
 * [extraDestinations] are added inside the Tervező tab's graph; only tests pass them.
 */
@Composable
internal fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
    push: PushMessages = koinInject(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val selectedTab = TopLevelTab.entries.firstOrNull { tab ->
        destination?.hierarchy?.any { it.hasRoute(tab.graph::class) } == true
    }
    // A task, which the user finishes or cancels, covers the tabs; the scanner the system bars too.
    val isFullScreen = destination?.hasRoute<ScannerRoute>() == true
    val isTask = destination?.hasRoute<RecipeFormRoute>() == true
    val isWide = LocalWindowInfo.current.containerDpSize.width >= RailFromWidth

    val hasPanes = hasRoomForPanes(roomBesideRail(), LocalDensity.current.fontScale)

    // The screens stay the same composition when the window crosses 600dp, so they keep their state,
    // and when the bar or the rail gives way to a task.
    val screens = remember(navController) {
        movableContentOf { contentModifier: Modifier ->
            val reducedMotion = CsuporkaTheme.reducedMotion
            val transitions = remember(reducedMotion) { ScreenTransitions(reducedMotion) }
            NavHost(
                navController = navController,
                startDestination = PlannerGraph,
                modifier = contentModifier,
                enterTransition = { transitions.enter },
                exitTransition = { transitions.exit },
                popEnterTransition = { transitions.enter },
                popExitTransition = { transitions.exit },
                predictivePopEnterTransition = { transitions.enter },
                predictivePopExitTransition = { transitions.exit },
            ) {
                plannerGraph(
                    navController = navController,
                    shoppingList = { ShoppingListPane() },
                    extraDestinations = {
                        recipesScreens(navController)
                        extraDestinations()
                    },
                )
                shoppingGraph(
                    onOpenPlanner = { navController.selectTab(TopLevelTab.PLANNER, TopLevelTab.SHOPPING) },
                )
                profileGraph(
                    navController = navController,
                    onOpenRecipes = { navController.navigate(RecipeListRoute) { launchSingleTop = true } },
                    extraDestinations = { recipesScreens(navController) },
                )
            }
        }
    }
    LaunchedEffect(navController, push) { push.taps.collect { navController.openPlanner() } }
    val onSelect = { tab: TopLevelTab -> navController.selectTab(tab, selectedTab) }

    CompositionLocalProvider(LocalHasPanes provides hasPanes) {
        if (isFullScreen) {
            screens(modifier.fillMaxSize())
        } else if (isTask) {
            Box(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                screens(Modifier.fillMaxSize())
            }
        } else if (isWide) {
            Row(modifier.fillMaxSize()) {
                AppNavRail {
                    TopLevelTab.RAIL_ORDER.forEach { tab ->
                        TabItem(tab, tab == selectedTab, onSelect, NavPlacement.Rail, Modifier.fillMaxWidth())
                    }
                }
                Box(Modifier.weight(1f).windowInsetsPadding(WideContentInsets)) {
                    screens(Modifier.fillMaxSize())
                }
            }
        } else {
            Column(modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).windowInsetsPadding(NarrowContentInsets)) {
                    screens(Modifier.fillMaxSize())
                }
                AppBottomNav {
                    TopLevelTab.BAR_ORDER.forEach { tab ->
                        TabItem(tab, tab == selectedTab, onSelect, NavPlacement.Bar, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** The width that the Nav Rail and the system bars leave for the screens, also while a task covers the rail. */
@Composable
private fun roomBesideRail(): Dp {
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    return LocalWindowInfo.current.containerDpSize.width - NavRailWidth -
        insets.calculateLeftPadding(LayoutDirection.Ltr) - insets.calculateRightPadding(LayoutDirection.Ltr)
}

/** The screens' insets beside the Nav Rail, which pads the start and the vertical edges itself. */
private val WideContentInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(
        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
    )

/** The screens' insets above the Bottom Nav, which pads the bottom edge itself. */
private val NarrowContentInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

/** A tab with an icon is a Nav Item; Tervező, without one, is the Nav Pot Item. */
@Composable
private fun TabItem(
    tab: TopLevelTab,
    selected: Boolean,
    onSelect: (TopLevelTab) -> Unit,
    placement: NavPlacement,
    modifier: Modifier,
) {
    val label = stringResource(tab.label)
    when (val icon = tab.icon) {
        null -> AppNavPotItem(label, selected, { onSelect(tab) }, modifier, placement)
        else -> AppNavItem(label, icon, selected, { onSelect(tab) }, modifier, placement)
    }
}

/** Opens the first screen of Tervező. Another tab keeps its screens, as when the user leaves it. */
private fun NavHostController.openPlanner() {
    val isInPlanner = currentDestination?.hierarchy?.any { it.hasRoute(TopLevelTab.PLANNER.graph::class) } == true
    if (!isInPlanner) selectTab(TopLevelTab.PLANNER, selectedTab = null)
    popBackStack(TopLevelTab.PLANNER.rootRoute, inclusive = false)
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
