package com.prekogdevs.csuporka.mobile.shopping

import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingRecipe
import com.prekogdevs.csuporka.mobile.planner.PLANNING_WINDOW_DAYS
import com.prekogdevs.csuporka.mobile.planner.PlanRepository
import com.prekogdevs.csuporka.mobile.recipes.RecipeRepository
import kotlin.uuid.Uuid
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

private const val MAX_MANUAL_ITEMS = 100

/**
 * Stands in for the backend so that the shopping list can be tried: it builds the list from the
 * plan of [plans] and the recipes of [recipes], and forgets the check marks and the manual items
 * when the app closes. `app-shopping-connect` replaces it with the real repository and deletes it.
 */
internal class InMemoryShoppingListRepository(
    private val plans: PlanRepository,
    private val recipes: RecipeRepository,
) : ShoppingListRepository {

    private var recipeItems: List<ShoppingItem.FromRecipe> = emptyList()
    private var manualItems: List<ShoppingItem.Manual> = emptyList()

    override suspend fun getShoppingList(): Result<ShoppingList, DataError> {
        val plan = when (val result = plans.getPlan()) {
            is Result.Error -> return result
            is Result.Success -> result.data
        }
        val planned = plan.entries.sortedBy { it.date }.groupBy({ it.recipe.id }, { it.date }).mapNotNull { (id, days) ->
            when (val result = recipes.getRecipe(id)) {
                is Result.Error -> if (result.error == DataError.NotFound) null else return result
                is Result.Success -> result.data to days
            }
        }
        val earlier = recipeItems.toMutableList()
        recipeItems = planned.flatMap { (recipe, _) -> recipe.ingredients.map { earlier.takeItem(recipe.id, it) } }
        return Result.Success(
            ShoppingList(
                from = plan.today,
                to = plan.today.plus(PLANNING_WINDOW_DAYS - 1, DateTimeUnit.DAY),
                recipes = planned.map { (recipe, days) ->
                    ShoppingRecipe(recipe.id, recipe.name, recipe.description, days)
                },
                items = recipeItems + manualItems,
            ),
        )
    }

    override suspend fun setChecked(id: ShoppingItemId, checked: Boolean): EmptyResult<DataError> {
        if ((recipeItems + manualItems).none { it.id == id }) return Result.Error(DataError.NotFound)
        recipeItems = recipeItems.map { if (it.id == id) it.copy(checked = checked) else it }
        manualItems = manualItems.map { if (it.id == id) it.copy(checked = checked) else it }
        return Result.Success(Unit)
    }

    override suspend fun addManualItem(text: String): Result<ShoppingItem.Manual, DataError> {
        if (manualItems.size >= MAX_MANUAL_ITEMS) return Result.Error(DataError.LimitReached)
        val item = ShoppingItem.Manual(ShoppingItemId(Uuid.random()), checked = false, text = text)
        manualItems = manualItems + item
        return Result.Success(item)
    }

    override suspend fun removeManualItems(ids: Set<ShoppingItemId>): EmptyResult<DataError> {
        manualItems = manualItems.filterNot { it.id in ids }
        return Result.Success(Unit)
    }
}

/** Takes the item of the same recipe and ingredient out of the earlier list, or makes a new one. */
private fun MutableList<ShoppingItem.FromRecipe>.takeItem(
    recipeId: RecipeId,
    ingredient: IngredientLine,
): ShoppingItem.FromRecipe {
    val index = indexOfFirst { it.recipeId == recipeId && it.ingredient == ingredient }
    if (index >= 0) return removeAt(index)
    return ShoppingItem.FromRecipe(ShoppingItemId(Uuid.random()), checked = false, recipeId, ingredient)
}
