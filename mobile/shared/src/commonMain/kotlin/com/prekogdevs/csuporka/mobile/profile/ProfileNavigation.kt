package com.prekogdevs.csuporka.mobile.profile

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

/** The graph of the Profil tab. */
@Serializable
data object ProfileGraph

/** The first screen of the Profil tab. */
@Serializable
data object ProfileRoute

/**
 * Adds the Profil tab's screens to the navigation graph.
 * [onOpenRecipes] opens the recipe collection. [extraDestinations] are added inside the tab's
 * graph: the recipe screens, which are a feature of their own.
 */
fun NavGraphBuilder.profileGraph(
    onOpenRecipes: () -> Unit,
    extraDestinations: NavGraphBuilder.() -> Unit = {},
) {
    navigation<ProfileGraph>(startDestination = ProfileRoute) {
        composable<ProfileRoute> { ProfilePlaceholderScreen(onOpenRecipes = onOpenRecipes) }
        extraDestinations()
    }
}
