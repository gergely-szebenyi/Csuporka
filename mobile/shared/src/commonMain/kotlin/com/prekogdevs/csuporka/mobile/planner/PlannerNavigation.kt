package com.prekogdevs.csuporka.mobile.planner

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import kotlinx.serialization.Serializable

/** The graph of the Tervező tab. */
@Serializable
data object PlannerGraph

/** The first screen of the Tervező tab. */
@Serializable
data object PlannerRoute

/**
 * Adds the Tervező tab's screens to the navigation graph. A tap on a planned day calls
 * [onRecipeClick]. [extraDestinations] are added inside the tab's graph.
 */
internal fun NavGraphBuilder.plannerGraph(
    onRecipeClick: (RecipeId) -> Unit,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
) {
    navigation<PlannerGraph>(startDestination = PlannerRoute) {
        composable<PlannerRoute> { PlannerRoot(onRecipeClick) }
        extraDestinations()
    }
}
