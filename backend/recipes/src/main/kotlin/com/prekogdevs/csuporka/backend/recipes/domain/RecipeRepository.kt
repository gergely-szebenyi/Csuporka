package com.prekogdevs.csuporka.backend.recipes.domain

import kotlin.uuid.Uuid

/** Every lookup names the household, so another household's recipe is simply not found. */
interface RecipeRepository {

    /** The household's recipes by name in Hungarian order, then by created time, then by ID. */
    fun findSummaries(householdId: Uuid): List<RecipeSummary>

    fun find(id: Uuid, householdId: Uuid): Recipe?

    /**
     * Like [find], but other changes of the same recipe wait until the current transaction ends.
     * Waits itself while another transaction is changing the recipe, and returns `null` when that
     * transaction deleted it.
     */
    fun findForChange(id: Uuid, householdId: Uuid): Recipe?

    /**
     * Inserts a new recipe or updates the stored one with the same ID. The household and the
     * created time of a stored recipe never change.
     */
    fun save(recipe: Recipe): Recipe

    /** Deletes the recipe with its ingredient lines and categories. */
    fun delete(recipe: Recipe)
}
