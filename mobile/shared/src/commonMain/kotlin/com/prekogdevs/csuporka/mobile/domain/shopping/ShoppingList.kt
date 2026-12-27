package com.prekogdevs.csuporka.mobile.domain.shopping

import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId

/**
 * A household's shopping list, as `openspec/specs/contract/domain-shopping-list/spec.md`,
 * requirement "Each household has one shopping list", defines.
 */
data class ShoppingList(val items: List<ShoppingItem>)

/**
 * One item of the shopping list, as `openspec/specs/contract/domain-shopping-list/spec.md`,
 * requirements "Shopping list items" and "Manual items", define.
 */
sealed interface ShoppingItem {
    val id: ShoppingItemId
    val checked: Boolean

    /** An item that comes from the recipe [recipeId]. */
    data class FromRecipe(
        override val id: ShoppingItemId,
        override val checked: Boolean,
        val recipeId: RecipeId,
    ) : ShoppingItem

    /** An item added by hand, with one line of free [text]. */
    data class Manual(
        override val id: ShoppingItemId,
        override val checked: Boolean,
        val text: String,
    ) : ShoppingItem
}
