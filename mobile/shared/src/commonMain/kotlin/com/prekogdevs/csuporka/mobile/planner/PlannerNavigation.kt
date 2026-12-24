package com.prekogdevs.csuporka.mobile.planner

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

/** The graph of the Tervező tab. */
@Serializable
data object PlannerGraph

/** The first screen of the Tervező tab. */
@Serializable
data object PlannerRoute

/**
 * Adds the Tervező tab's screens to the navigation graph.
 * [extraDestinations] are added inside the tab's graph; only tests pass them.
 */
fun NavGraphBuilder.plannerGraph(extraDestinations: NavGraphBuilder.() -> Unit = {}) {
    navigation<PlannerGraph>(startDestination = PlannerRoute) {
        composable<PlannerRoute> { PlannerPlaceholderScreen() }
        extraDestinations()
    }
}
