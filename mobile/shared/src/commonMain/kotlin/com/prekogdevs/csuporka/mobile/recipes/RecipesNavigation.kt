package com.prekogdevs.csuporka.mobile.recipes

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

/** The household's recipe collection. */
@Serializable
internal data object RecipeListRoute

/** A recipe's details. [recipeId] is the recipe's ID as text, because a route holds simple values. */
@Serializable
internal data class RecipeDetailRoute(val recipeId: String)

/**
 * Adds the recipe screens to the graph of the tab they open in.
 *
 * Going back names the screen to leave, so a second tap on the back button, while the screen is
 * still disappearing, does not leave the next one too.
 */
internal fun NavGraphBuilder.recipesScreens(navController: NavHostController) {
    composable<RecipeListRoute> {
        RecipeListRoot(
            onBackClick = { navController.popBackStack<RecipeListRoute>(inclusive = true) },
            onRecipeClick = { id ->
                navController.navigate(RecipeDetailRoute(id.value.toString())) { launchSingleTop = true }
            },
        )
    }
    composable<RecipeDetailRoute> { entry ->
        RecipeDetailRoot(
            recipeId = RecipeId(Uuid.parse(entry.toRoute<RecipeDetailRoute>().recipeId)),
            onBackClick = { navController.popBackStack<RecipeDetailRoute>(inclusive = true) },
            onBackToList = { navController.popBackStack<RecipeListRoute>(inclusive = false) },
        )
    }
}
