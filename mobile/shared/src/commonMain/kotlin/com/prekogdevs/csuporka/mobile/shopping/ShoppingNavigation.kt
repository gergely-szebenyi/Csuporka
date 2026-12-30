package com.prekogdevs.csuporka.mobile.shopping

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

/** The graph of the Bevásárlás tab. */
@Serializable
data object ShoppingGraph

/** The first screen of the Bevásárlás tab. */
@Serializable
data object ShoppingRoute

/**
 * Adds the Bevásárlás tab's screens to the navigation graph.
 * [onOpenPlanner] leads to the Tervező tab, where the list gets its recipes from.
 */
internal fun NavGraphBuilder.shoppingGraph(onOpenPlanner: () -> Unit) {
    navigation<ShoppingGraph>(startDestination = ShoppingRoute) {
        composable<ShoppingRoute> { ShoppingListRoot(onOpenPlanner) }
    }
}
