package com.prekogdevs.csuporka.mobile.shopping

import com.prekogdevs.csuporka.mobile.domain.HungarianOrder
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingRecipe

/**
 * The shopping list as the screen shows it.
 *
 * @property toBuy the unchecked rows.
 * @property checked the checked rows.
 */
internal data class MergedShoppingList(
    val toBuy: List<ShoppingRow>,
    val checked: List<ShoppingRow>,
    val recipes: List<RecipeOnList>,
) {
    val isEmpty get() = toBuy.isEmpty() && checked.isEmpty() && recipes.isEmpty()
    val hasCheckedManualItem get() = checked.any { it.ingredients.isEmpty() }
}

/**
 * Items that are bought together, all checked or all unchecked.
 *
 * @property key tells the row apart from the others with the same check mark.
 * @property ingredients the lines whose quantities the row shows; empty for a manual item.
 */
internal data class ShoppingRow(
    val key: String,
    val name: String,
    val ingredients: List<IngredientLine>,
    val ids: List<ShoppingItemId>,
)

internal data class RecipeOnList(val recipe: ShoppingRecipe, val items: List<ShoppingItem.FromRecipe>) {
    val checkedCount get() = items.count { it.checked }
}

/**
 * Makes one row of the ingredients whose names differ only in case or in the spaces around them.
 * Ingredients are in alphabetical order, with the manual items after them, each in its own row.
 */
internal fun ShoppingList.merge(): MergedShoppingList {
    val byRecipe = items.filterIsInstance<ShoppingItem.FromRecipe>().groupBy { it.recipeId }
    val onList = recipes.map { RecipeOnList(it, byRecipe[it.id].orEmpty()) }
    val (checkedIngredients, openIngredients) = onList.flatMap { it.items }.partition { it.checked }
    val (checkedManual, openManual) = items.filterIsInstance<ShoppingItem.Manual>().partition { it.checked }
    return MergedShoppingList(
        toBuy = mergeIngredients(openIngredients) + openManual.map(::manualRow),
        checked = mergeIngredients(checkedIngredients) + checkedManual.map(::manualRow),
        recipes = onList,
    )
}

private fun mergeIngredients(items: List<ShoppingItem.FromRecipe>): List<ShoppingRow> =
    items.groupBy { it.ingredient.name.trim().lowercase() }
        .map { (name, same) ->
            ShoppingRow(
                key = "ingredient $name",
                name = same.first().ingredient.name.trim(),
                ingredients = same.map { it.ingredient },
                ids = same.map { it.id },
            )
        }
        .sortedWith(compareBy(HungarianOrder) { it.name })

private fun manualRow(item: ShoppingItem.Manual) =
    ShoppingRow(key = "manual ${item.id.value}", name = item.text, ingredients = emptyList(), ids = listOf(item.id))
