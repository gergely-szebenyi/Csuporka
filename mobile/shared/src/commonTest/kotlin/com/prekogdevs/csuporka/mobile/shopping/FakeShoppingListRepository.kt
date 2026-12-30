package com.prekogdevs.csuporka.mobile.shopping

import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingRecipe
import com.prekogdevs.csuporka.mobile.recipes.recipeId
import kotlin.uuid.Uuid
import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.LocalDate

/** Answers with the results it is given. While [holdList] or [holdSave] is set, a call waits for it. */
internal class FakeShoppingListRepository : ShoppingListRepository {

    var list: Result<ShoppingList, DataError> = Result.Success(shoppingList())
    var checking: EmptyResult<DataError> = Result.Success(Unit)

    /** Items that answer with their own result instead of [checking]. */
    val checkingOf = mutableMapOf<ShoppingItemId, EmptyResult<DataError>>()
    var adding: Result<ShoppingItem.Manual, DataError> = Result.Error(DataError.Server)
    var removal: EmptyResult<DataError> = Result.Success(Unit)
    var holdList: CompletableDeferred<Unit>? = null
    var holdSave: CompletableDeferred<Unit>? = null

    var listCalls = 0
        private set
    val checks = mutableListOf<Pair<ShoppingItemId, Boolean>>()
    val added = mutableListOf<String>()
    val removed = mutableListOf<Set<ShoppingItemId>>()

    override suspend fun getShoppingList(): Result<ShoppingList, DataError> {
        listCalls++
        val answer = list
        holdList?.await()
        return answer
    }

    override suspend fun setChecked(id: ShoppingItemId, checked: Boolean): EmptyResult<DataError> {
        checks += id to checked
        val answer = checkingOf[id] ?: checking
        holdSave?.await()
        return answer
    }

    override suspend fun addManualItem(text: String): Result<ShoppingItem.Manual, DataError> {
        added += text
        val answer = adding
        holdSave?.await()
        return answer
    }

    override suspend fun removeManualItems(ids: Set<ShoppingItemId>): EmptyResult<DataError> {
        removed += ids
        val answer = removal
        holdSave?.await()
        return answer
    }
}

internal fun shoppingItemId(number: Int) =
    ShoppingItemId(Uuid.parse("00000000-0000-4000-a000-${number.toString().padStart(12, '0')}"))

internal fun manualItem(number: Int, text: String, checked: Boolean = false) =
    ShoppingItem.Manual(shoppingItemId(number), checked, text)

/** [quantity] g of the ingredient [name] of the recipe number [recipe]. */
internal fun recipeItem(number: Int, name: String, recipe: Int = 1, checked: Boolean = false, quantity: String = "500") =
    ShoppingItem.FromRecipe(
        id = shoppingItemId(number),
        checked = checked,
        recipeId = recipeId(recipe),
        ingredient = IngredientLine(quantity, MeasurementUnit.GRAM, name),
    )

/** A recipe planned for these days of December 2026. */
internal fun shoppingRecipe(number: Int, name: String, vararg days: Int, description: String = "") =
    ShoppingRecipe(recipeId(number), name, description, days.map { LocalDate(2026, 12, it) })

/** The list of December 5-11. */
internal fun shoppingList(recipes: List<ShoppingRecipe> = emptyList(), vararg items: ShoppingItem) =
    ShoppingList(LocalDate(2026, 12, 5), LocalDate(2026, 12, 11), recipes, items.toList())
