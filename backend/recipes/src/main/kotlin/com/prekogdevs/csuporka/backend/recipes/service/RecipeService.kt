package com.prekogdevs.csuporka.backend.recipes.service

import com.prekogdevs.csuporka.backend.common.error.NotFoundException
import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeRepository
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import com.prekogdevs.csuporka.contract.recipe.Category
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid

/**
 * The recipes of one household. A recipe that does not exist or belongs to another household fails
 * with [NotFoundException].
 */
@Service
class RecipeService(
    private val recipes: RecipeRepository,
    private val clock: Clock,
) {

    @Transactional(readOnly = true)
    fun list(householdId: Uuid): List<RecipeSummary> = recipes.findSummaries(householdId)

    @Transactional(readOnly = true)
    fun get(id: Uuid, householdId: Uuid): Recipe = recipes.find(id, householdId) ?: throw NotFoundException()

    @Transactional
    fun create(
        householdId: Uuid,
        name: String,
        description: String,
        ingredients: List<IngredientLine>,
        categories: Set<Category>,
    ): Recipe {
        val now = clock.instant().toKotlinInstant()
        return recipes.save(
            Recipe(
                id = Uuid.random(),
                householdId = householdId,
                name = name,
                description = description,
                ingredients = ingredients,
                categories = categories,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    /** Replaces the whole recipe. Of simultaneous updates the last one wins as a whole. */
    @Transactional
    fun update(
        id: Uuid,
        householdId: Uuid,
        name: String,
        description: String,
        ingredients: List<IngredientLine>,
        categories: Set<Category>,
    ): Recipe {
        val stored = recipes.findForChange(id, householdId) ?: throw NotFoundException()
        return recipes.save(
            stored.copy(
                name = name,
                description = description,
                ingredients = ingredients,
                categories = categories,
                // Read after the wait for the lock, so the last update also has the last time.
                updatedAt = clock.instant().toKotlinInstant(),
            ),
        )
    }

    @Transactional
    fun delete(id: Uuid, householdId: Uuid) {
        val stored = recipes.findForChange(id, householdId) ?: throw NotFoundException()
        recipes.delete(stored)
    }
}
