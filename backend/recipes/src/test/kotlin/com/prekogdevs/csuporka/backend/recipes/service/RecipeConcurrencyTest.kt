package com.prekogdevs.csuporka.backend.recipes.service

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.prekogdevs.csuporka.backend.common.error.NotFoundException
import com.prekogdevs.csuporka.backend.recipes.RecipesTestApplication
import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import kotlin.uuid.Uuid

/**
 * Two requests on one recipe at the same time. The first holds the row lock in an open
 * transaction; the test commits it only after Postgres reports that the second one is waiting.
 */
@SpringBootTest(classes = [RecipesTestApplication::class], webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RecipeConcurrencyTest @Autowired constructor(
    private val service: RecipeService,
    private val transactions: TransactionTemplate,
    private val jdbc: JdbcTemplate,
) {

    private val household = Uuid.random()

    @BeforeEach
    fun cleanTables() {
        jdbc.execute("TRUNCATE recipes.recipes CASCADE")
    }

    @Test
    fun `of two simultaneous updates the later one is stored whole`() {
        val recipe = storedRecipe()

        val second = whileFirstIsOpen(
            recipe,
            first = { service.update(recipe.id, household, "Első", "első", lines("a", "b", "c"), setOf(Category.FISH)) },
            second = { service.update(recipe.id, household, "Második", "", lines("x", "y"), setOf(Category.RICE)) },
        ).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        assertThat(second.name).isEqualTo("Második")
        assertThat(second.ingredients).isEqualTo(lines("x", "y"))
        assertThat(second.categories).isEqualTo(setOf(Category.RICE))
        assertThat(service.get(recipe.id, household)).isEqualTo(second)
    }

    @Test
    fun `an update during a deletion finds no recipe, and nothing is left behind`() {
        val recipe = storedRecipe()

        val update = whileFirstIsOpen(
            recipe,
            first = { service.delete(recipe.id, household) },
            second = { service.update(recipe.id, household, "Második", "", lines("x", "y"), setOf(Category.RICE)) },
        )

        val failure = runCatching { update.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }.exceptionOrNull()
        assertFailure { throw (failure as? ExecutionException)?.cause ?: AssertionError("Got $failure") }
            .isInstanceOf<NotFoundException>()
        listOf("recipes", "recipe_ingredients", "recipe_categories").forEach { table ->
            assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes.$table", Int::class.java)).isEqualTo(0)
        }
    }

    private fun <T> whileFirstIsOpen(recipe: Recipe, first: () -> Unit, second: () -> T): CompletableFuture<T> =
        transactions.execute {
            jdbc.queryForList(
                "SELECT id FROM recipes.recipes WHERE id = ? FOR UPDATE",
                UUID.fromString(recipe.id.toString()),
            )
            first()
            CompletableFuture.supplyAsync { second() }.also { awaitWaitingRequest(it) }
        }!!

    /** Returns once some database session waits for a lock. */
    private fun awaitWaitingRequest(request: CompletableFuture<*>) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
        while (waitingSessions() == 0) {
            check(!request.isDone) { "The second request did not wait for the first" }
            check(System.nanoTime() < deadline) { "The second request never reached the lock" }
            Thread.sleep(20)
        }
    }

    private fun waitingSessions(): Int = jdbc.queryForObject(
        "SELECT count(*) FROM pg_stat_activity WHERE datname = current_database() AND wait_event_type = 'Lock'",
        Int::class.java,
    )!!

    private fun storedRecipe(): Recipe =
        service.create(household, "Eredeti", "", lines("eredeti"), setOf(Category.MEAT))

    private fun lines(vararg names: String) = names.map { IngredientLine("1", MeasurementUnit.PIECE, it) }

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
