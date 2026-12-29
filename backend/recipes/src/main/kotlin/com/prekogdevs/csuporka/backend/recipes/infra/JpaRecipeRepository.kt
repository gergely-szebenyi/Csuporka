package com.prekogdevs.csuporka.backend.recipes.infra

import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeRepository
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

/** Runs inside the service's transactions. */
@Component
class JpaRecipeRepository(
    private val recipes: SpringDataRecipeRepository,
) : RecipeRepository {

    override fun findSummaries(householdId: Uuid): List<RecipeSummary> =
        recipes.findCollection(householdId.toJavaUuid()).map { it.toSummary() }

    override fun find(id: Uuid, householdId: Uuid): Recipe? =
        recipes.findWhole(id.toJavaUuid(), householdId.toJavaUuid())?.toDomain()

    override fun findForChange(id: Uuid, householdId: Uuid): Recipe? =
        recipes.findLocked(id.toJavaUuid(), householdId.toJavaUuid())?.toDomain()

    override fun save(recipe: Recipe): Recipe {
        val stored = recipes.findByIdOrNull(recipe.id.toJavaUuid())
        val entity = stored?.apply { replaceContent(recipe) } ?: recipe.toEntity()
        return recipes.saveAndFlush(entity).toDomain()
    }

    override fun delete(recipe: Recipe) = recipes.deleteById(recipe.id.toJavaUuid())
}
