package com.prekogdevs.csuporka.mobile.shopping

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItemId
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList

/** The longest manual item, from `domain-shopping-list`, "Manual items". `be-shopping` puts it in the contract. */
internal const val MANUAL_ITEM_MAX_LENGTH = 100

/** The household's shopping list. No function throws; every failure is a [DataError]. */
internal interface ShoppingListRepository {

    /**
     * The list, brought up to date with the plan. An item whose recipe is still planned keeps its
     * check mark, and manual items stay.
     */
    suspend fun getShoppingList(): Result<ShoppingList, DataError>

    /** Checks or unchecks an item, or gives [DataError.NotFound] when it is not on the list any more. */
    suspend fun setChecked(id: ShoppingItemId, checked: Boolean): EmptyResult<DataError>

    /** Adds a manual item, or gives [DataError.LimitReached] when the list already holds 100 of them. */
    suspend fun addManualItem(text: String): Result<ShoppingItem.Manual, DataError>

    /** Deletes manual items for good. One that is already gone is not a failure. */
    suspend fun removeManualItems(ids: Set<ShoppingItemId>): EmptyResult<DataError>
}
