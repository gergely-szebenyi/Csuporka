package com.prekogdevs.csuporka.backend.recipes.service

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import com.prekogdevs.csuporka.backend.common.error.NotFoundException
import com.prekogdevs.csuporka.backend.common.test.MutableClock
import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeRepository
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import org.junit.jupiter.api.Test
import java.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** The service's rules, with an in-memory repository and a movable clock. */
class RecipeServiceTest {

    private val start = Instant.parse("2026-12-29T10:00:00Z")
    private val clock = MutableClock(java.time.Instant.parse("2026-12-29T10:00:00Z"))
    private val repository = FakeRecipeRepository()
    private val service = RecipeService(repository, clock)

    private val household = Uuid.random()
    private val otherHousehold = Uuid.random()
    private val salt = IngredientLine("1", MeasurementUnit.PINCH, "Só")

    @Test
    fun `a new recipe belongs to the household and has equal created and updated times`() {
        val recipe = create()

        assertThat(recipe).isEqualTo(
            Recipe(recipe.id, household, "Lecsó", "Nyári", listOf(salt), setOf(Category.MEAT), start, start),
        )
        assertThat(service.get(recipe.id, household)).isEqualTo(recipe)
    }

    @Test
    fun `two recipes with the same name are separate recipes`() {
        assertThat(create().id).isNotEqualTo(create().id)
        assertThat(repository.stored.size).isEqualTo(2)
    }

    @Test
    fun `an update replaces the content and keeps the ID, the household and the created time`() {
        val recipe = create()
        clock.advanceBy(Duration.ofMinutes(5))

        val updated = service.update(recipe.id, household, "Bableves", "", emptyList(), setOf(Category.PASTA))

        assertThat(updated).isEqualTo(
            Recipe(
                recipe.id, household, "Bableves", "", emptyList(), setOf(Category.PASTA),
                start, Instant.parse("2026-12-29T10:05:00Z"),
            ),
        )
        assertThat(service.get(recipe.id, household)).isEqualTo(updated)
    }

    @Test
    fun `an update with the same values still sets the updated time`() {
        val recipe = create()
        clock.advanceBy(Duration.ofMinutes(5))

        val updated = update(recipe.id, household)

        assertThat(updated).isEqualTo(recipe.copy(updatedAt = Instant.parse("2026-12-29T10:05:00Z")))
    }

    @Test
    fun `a missing recipe cannot be read, updated or deleted`() {
        val missing = Uuid.random()

        assertFailure { service.get(missing, household) }.isInstanceOf<NotFoundException>()
        assertFailure { update(missing, household) }.isInstanceOf<NotFoundException>()
        assertFailure { service.delete(missing, household) }.isInstanceOf<NotFoundException>()
        assertThat(repository.stored).isEmpty()
    }

    @Test
    fun `another household's recipe cannot be read, updated or deleted, and stays unchanged`() {
        val recipe = create()
        clock.advanceBy(Duration.ofMinutes(5))

        assertFailure { service.get(recipe.id, otherHousehold) }.isInstanceOf<NotFoundException>()
        assertFailure { update(recipe.id, otherHousehold) }.isInstanceOf<NotFoundException>()
        assertFailure { service.delete(recipe.id, otherHousehold) }.isInstanceOf<NotFoundException>()
        assertThat(service.list(otherHousehold)).isEmpty()
        assertThat(repository.stored).isEqualTo(mapOf(recipe.id to recipe))
    }

    @Test
    fun `a deleted recipe is gone, and a second deletion fails`() {
        val recipe = create()

        service.delete(recipe.id, household)

        assertThat(service.list(household)).isEmpty()
        assertFailure { service.delete(recipe.id, household) }.isInstanceOf<NotFoundException>()
    }

    private fun create() = service.create(household, "Lecsó", "Nyári", listOf(salt), setOf(Category.MEAT))

    private fun update(id: Uuid, householdId: Uuid) =
        service.update(id, householdId, "Lecsó", "Nyári", listOf(salt), setOf(Category.MEAT))
}

private class FakeRecipeRepository : RecipeRepository {

    val stored = mutableMapOf<Uuid, Recipe>()

    override fun findSummaries(householdId: Uuid): List<RecipeSummary> = stored.values
        .filter { it.householdId == householdId }
        .map { RecipeSummary(it.id, it.name, it.categories) }

    override fun find(id: Uuid, householdId: Uuid): Recipe? = stored[id]?.takeIf { it.householdId == householdId }

    override fun findForChange(id: Uuid, householdId: Uuid): Recipe? = find(id, householdId)

    override fun save(recipe: Recipe): Recipe = recipe.also { stored[it.id] = it }

    override fun delete(recipe: Recipe) {
        stored.remove(recipe.id)
    }
}
