package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.prekogdevs.csuporka.mobile.recipes.RecipePanes
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

/** The graph of the Tervező tab. */
@Serializable
data object PlannerGraph

/** The first screen of the Tervező tab. */
@Serializable
data object PlannerRoute

/**
 * Adds the Tervező tab's screens to the navigation graph. In a wide window the [shoppingList] stands
 * beside a planned week until a recipe is opened. [extraDestinations] are added inside the tab's
 * graph.
 */
internal fun NavGraphBuilder.plannerGraph(
    navController: NavHostController,
    shoppingList: @Composable () -> Unit,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
) {
    navigation<PlannerGraph>(startDestination = PlannerRoute) {
        composable<PlannerRoute> { entry ->
            val viewModel = koinViewModel<PlannerViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            RecipePanes(
                navController = navController,
                entry = entry,
                beside = shoppingList.takeIf { state.plan?.entries.orEmpty().isNotEmpty() },
            ) { onRecipeClick, deletions -> PlannerRoot(onRecipeClick, deletions, viewModel) }
        }
        extraDestinations()
    }
}
