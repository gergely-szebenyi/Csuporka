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

/** The form of the recipe [recipeId], or of a new one. It is a task, so it covers the tabs. */
@Serializable
internal data class RecipeFormRoute(val recipeId: String? = null)

/**
 * Adds the recipe screens to the graph of the tab they open in: Profil for the collection, Tervező
 * for a planned recipe. Each tab finds its own copy of a route first.
 *
 * Going back names the screen to leave, so a second tap on the back button, while the screen is
 * still disappearing, does not leave the next one too.
 */
internal fun NavGraphBuilder.recipesScreens(navController: NavHostController) {
    composable<RecipeListRoute> {
        RecipeListRoot(
            onBackClick = { navController.popBackStack<RecipeListRoute>(inclusive = true) },
            onAddClick = { navController.navigate(RecipeFormRoute()) { launchSingleTop = true } },
            onRecipeClick = navController::openRecipe,
        )
    }
    composable<RecipeDetailRoute> { entry ->
        val recipeId = entry.toRoute<RecipeDetailRoute>().recipeId
        RecipeDetailRoot(
            recipeId = RecipeId(Uuid.parse(recipeId)),
            onBackClick = { navController.popBackStack<RecipeDetailRoute>(inclusive = true) },
            onEditClick = { navController.navigate(RecipeFormRoute(recipeId)) { launchSingleTop = true } },
            onBackToList = {
                // A recipe opened from the planner has no collection below it.
                if (!navController.popBackStack<RecipeListRoute>(inclusive = false)) {
                    navController.popBackStack<RecipeDetailRoute>(inclusive = true)
                }
            },
        )
    }
    composable<RecipeFormRoute> { entry ->
        RecipeFormRoot(
            recipeId = entry.toRoute<RecipeFormRoute>().recipeId?.let { RecipeId(Uuid.parse(it)) },
            onClose = { navController.popBackStack<RecipeFormRoute>(inclusive = true) },
        )
    }
}

/** Opens a recipe's details in the current tab. */
internal fun NavHostController.openRecipe(id: RecipeId) {
    navigate(RecipeDetailRoute(id.value.toString())) { launchSingleTop = true }
}
