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
 * [extraDestinations] are added inside the tab's graph; only tests pass them.
 */
fun NavGraphBuilder.shoppingGraph(extraDestinations: NavGraphBuilder.() -> Unit = {}) {
    navigation<ShoppingGraph>(startDestination = ShoppingRoute) {
        composable<ShoppingRoute> { ShoppingPlaceholderScreen() }
        extraDestinations()
    }
}
