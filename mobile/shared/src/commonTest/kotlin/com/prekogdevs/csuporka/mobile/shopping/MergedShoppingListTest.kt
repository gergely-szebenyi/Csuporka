package com.prekogdevs.csuporka.mobile.shopping

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import kotlin.test.Test

class MergedShoppingListTest {

    private val recipes = listOf(shoppingRecipe(1, "Paprikás csirke", 5), shoppingRecipe(2, "Rakott krumpli", 6))

    private fun merge(vararg items: ShoppingItem) = shoppingList(recipes, *items).merge()

    private fun List<ShoppingRow>.names() = map { it.name }

    @Test
    fun sameIngredientOfTwoRecipes_isOneRow_inTheOrderOfTheRecipes() {
        val second = recipeItem(1, " tejföl ", recipe = 2, quantity = "300")
        val first = recipeItem(2, "Tejföl", recipe = 1, quantity = "400")

        val row = merge(second, first).toBuy.single()

        assertThat(row.name).isEqualTo("Tejföl")
        assertThat(row.ingredients.map { it.quantity }).containsExactly("400", "300")
        assertThat(row.ids).containsExactly(first.id, second.id)
    }

    @Test
    fun otherSpelling_isAnotherRow() {
        assertThat(merge(recipeItem(1, "Tejfol"), recipeItem(2, "Tejföl", recipe = 2)).toBuy.names())
            .containsExactly("Tejfol", "Tejföl")
    }

    @Test
    fun partlyBoughtIngredient_isInBothLists() {
        val bought = recipeItem(1, "Tejföl", checked = true)
        val missing = recipeItem(2, "Tejföl", recipe = 2)

        val list = merge(bought, missing)

        assertThat(list.toBuy.single().ids).containsExactly(missing.id)
        assertThat(list.checked.single().ids).containsExactly(bought.id)
    }

    @Test
    fun manualItems_areLastInTheirOwnOrder_andNeverMerged() {
        val list = merge(
            manualItem(1, "Tejföl"),
            manualItem(2, "Alma"),
            manualItem(3, "Alma"),
            recipeItem(4, "Tejföl"),
            recipeItem(5, "Burgonya", recipe = 2),
        )

        assertThat(list.toBuy.names()).containsExactly("Burgonya", "Tejföl", "Tejföl", "Alma", "Alma")
        assertThat(list.toBuy.map { it.key }.distinct().size).isEqualTo(5)
    }

    @Test
    fun onlyACheckedManualItem_canBeRemoved() {
        assertThat(merge(manualItem(1, "Tej"), recipeItem(2, "Só", checked = true)).hasCheckedManualItem).isFalse()
        assertThat(merge(manualItem(1, "Tej", checked = true)).hasCheckedManualItem).isTrue()
    }

    @Test
    fun recipes_countTheirCheckedIngredients() {
        val list = merge(recipeItem(1, "Só", checked = true), recipeItem(2, "Liszt"), manualItem(3, "Tej", checked = true))

        assertThat(list.recipes.map { it.checkedCount to it.items.size }).containsExactly(1 to 2, 0 to 0)
    }

    @Test
    fun listWithARecipeOnly_isNotEmpty() {
        assertThat(merge().isEmpty).isFalse()
        assertThat(merge().toBuy).isEmpty()
        assertThat(shoppingList().merge().isEmpty).isTrue()
    }
}
