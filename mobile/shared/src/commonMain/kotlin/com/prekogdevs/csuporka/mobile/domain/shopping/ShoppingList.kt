package com.prekogdevs.csuporka.mobile.domain.shopping

import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import kotlinx.datetime.LocalDate

/**
 * A household's shopping list, as `openspec/specs/contract/domain-shopping-list/spec.md`,
 * requirement "Each household has one shopping list", defines.
 *
 * @property from the first day whose recipes are on the list: the backend's today.
 * @property to the last day whose recipes are on the list.
 * @property recipes the recipes planned for those days, each once, by their first day.
 * @property items the items in the order they are shown.
 */
data class ShoppingList(
    val from: LocalDate,
    val to: LocalDate,
    val recipes: List<ShoppingRecipe>,
    val items: List<ShoppingItem>,
)

/**
 * A planned recipe on the shopping list. It has no items when it has no ingredients.
 *
 * @property description the recipe's description; `""` when there is none.
 * @property days the days it is planned for, in order.
 */
data class ShoppingRecipe(
    val id: RecipeId,
    val name: String,
    val description: String,
    val days: List<LocalDate>,
)

/**
 * One item of the shopping list, as `openspec/specs/contract/domain-shopping-list/spec.md`,
 * requirements "Shopping list items" and "Manual items", define.
 */
sealed interface ShoppingItem {
    val id: ShoppingItemId
    val checked: Boolean

    /** The [ingredient] of the recipe [recipeId]. */
    data class FromRecipe(
        override val id: ShoppingItemId,
        override val checked: Boolean,
        val recipeId: RecipeId,
        val ingredient: IngredientLine,
    ) : ShoppingItem

    /** An item added by hand, with one line of free [text]. */
    data class Manual(
        override val id: ShoppingItemId,
        override val checked: Boolean,
        val text: String,
    ) : ShoppingItem
}
