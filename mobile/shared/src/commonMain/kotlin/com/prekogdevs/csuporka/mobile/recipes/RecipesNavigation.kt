package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.panes.DetailPanes
import com.prekogdevs.csuporka.mobile.panes.MoveToPaneWhenWide
import com.prekogdevs.csuporka.mobile.panes.closePane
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
    composable<RecipeListRoute> { entry ->
        RecipePanes(navController, entry) { onRecipeClick, deletions ->
            RecipeListRoot(
                onBackClick = { navController.popBackStack<RecipeListRoute>(inclusive = true) },
                onAddClick = { navController.navigate(RecipeFormRoute()) { launchSingleTop = true } },
                onRecipeClick = onRecipeClick,
                deletions = deletions,
            )
        }
    }
    composable<RecipeDetailRoute> { entry ->
        val recipeId = entry.toRoute<RecipeDetailRoute>().recipeId
        MoveToPaneWhenWide(navController, entry, opened = recipeId)
        RecipeDetailRoot(
            recipeId = RecipeId(Uuid.parse(recipeId)),
            onBackClick = { navController.popBackStack<RecipeDetailRoute>(inclusive = true) },
            onEditClick = { navController.editRecipe(recipeId) },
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
            onDeleted = navController::leaveDeletedRecipe,
        )
    }
}

private fun NavHostController.editRecipe(recipeId: String) {
    navigate(RecipeFormRoute(recipeId)) { launchSingleTop = true }
}

/** From the form of a deleted recipe to the screen the recipe was opened from. */
private fun NavHostController.leaveDeletedRecipe() {
    val below = previousBackStackEntry
    if (below?.destination?.hasRoute<RecipeDetailRoute>() == true) {
        popBackStack<RecipeDetailRoute>(inclusive = true)
    } else {
        below?.closePane()
        popBackStack<RecipeFormRoute>(inclusive = true)
    }
}

/**
 * The screen of [entry], from which recipes are opened, with the open one: beside it in a wide
 * window, over it in a narrow one. [first] gets the function that opens a recipe, and how many
 * turned out to be gone beside it, after which it has to load again.
 */
@Composable
internal fun RecipePanes(
    navController: NavHostController,
    entry: NavBackStackEntry,
    beside: (@Composable () -> Unit)? = null,
    first: @Composable (onRecipeClick: (RecipeId) -> Unit, deletions: Int) -> Unit,
) {
    var deletions by remember { mutableIntStateOf(0) }
    DetailPanes(
        navController = navController,
        entry = entry,
        navigateTo = { recipeId -> navController.navigate(RecipeDetailRoute(recipeId)) { launchSingleTop = true } },
        detail = { recipeId, close ->
            RecipeDetailRoot(
                recipeId = RecipeId(Uuid.parse(recipeId)),
                onBackClick = close,
                onEditClick = { navController.editRecipe(recipeId) },
                onBackToList = {
                    close()
                    deletions++
                },
            )
        },
        beside = beside,
    ) { open -> first({ open(it.value.toString()) }, deletions) }
}
