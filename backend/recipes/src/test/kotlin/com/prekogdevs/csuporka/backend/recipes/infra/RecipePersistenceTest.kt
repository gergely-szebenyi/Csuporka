package com.prekogdevs.csuporka.backend.recipes.infra

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNull
import com.prekogdevs.csuporka.backend.recipes.RecipesTestApplication
import com.prekogdevs.csuporka.backend.recipes.domain.IngredientLine
import com.prekogdevs.csuporka.backend.recipes.domain.Recipe
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeRepository
import com.prekogdevs.csuporka.backend.recipes.domain.RecipeSummary
import com.prekogdevs.csuporka.contract.recipe.Category
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.support.TransactionTemplate
import java.util.UUID
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The recipe tables on a real Postgres with the real migration. Each repository call runs in its
 * own committed transaction, as the service runs it.
 */
@SpringBootTest(classes = [RecipesTestApplication::class], webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RecipePersistenceTest @Autowired constructor(
    private val recipes: RecipeRepository,
    private val transactions: TransactionTemplate,
    private val jdbc: JdbcTemplate,
) {

    private val monday = Instant.parse("2026-12-28T10:00:00.123456Z")
    private val tuesday = Instant.parse("2026-12-29T10:00:00Z")
    private val household = Uuid.random()

    @BeforeEach
    fun cleanTables() {
        jdbc.execute("TRUNCATE recipes.recipes CASCADE")
    }

    @Test
    fun `a whole recipe is read back as it was saved, with its lines in order`() {
        val recipe = recipe(
            description = "Innen: https://example.com/lencse",
            ingredients = listOf(
                IngredientLine("25", MeasurementUnit.DECAGRAM, "Lencse"),
                IngredientLine("1-2", MeasurementUnit.PIECE, "Vöröshagyma"),
                IngredientLine("1-2", MeasurementUnit.PIECE, "Vöröshagyma"),
                IngredientLine("1", MeasurementUnit.PIECE, "Babérlevél"),
            ),
            categories = setOf(Category.VEGETABLE_STEW, Category.MEAT),
        )

        assertThat(save(recipe)).isEqualTo(recipe)
        assertThat(find(recipe.id)).isEqualTo(recipe)
    }

    @Test
    fun `a recipe with only a name is read back with nothing else`() {
        val recipe = save(recipe(name = "Bableves"))

        assertThat(find(recipe.id)).isEqualTo(recipe)
        assertThat(summaries()).containsExactly(RecipeSummary(recipe.id, "Bableves", emptySet()))
    }

    @Test
    fun `every unit and category of the contract can be stored`() {
        val recipe = recipe(
            ingredients = MeasurementUnit.entries.map { IngredientLine("1", it, it.name) },
            categories = Category.entries.toSet(),
        )

        save(recipe)

        assertThat(find(recipe.id)).isEqualTo(recipe)
    }

    @Test
    fun `texts at their longest are stored unchanged`() {
        val recipe = recipe(
            name = "Ő".repeat(100),
            description = "ű".repeat(5000),
            ingredients = List(50) { IngredientLine("9".repeat(20), MeasurementUnit.GRAM, "á".repeat(100)) },
        )

        save(recipe)

        assertThat(find(recipe.id)).isEqualTo(recipe)
    }

    @Test
    fun `saving a stored recipe again replaces its lines and categories`() {
        val lencse = IngredientLine("25", MeasurementUnit.DECAGRAM, "Lencse")
        val hagyma = IngredientLine("1", MeasurementUnit.PIECE, "Vöröshagyma")
        val babér = IngredientLine("1", MeasurementUnit.PIECE, "Babérlevél")
        val recipe = save(recipe(ingredients = listOf(lencse, hagyma, babér), categories = setOf(Category.MEAT, Category.RICE)))
        val changed = recipe.copy(
            name = "Lencsefőzelék",
            ingredients = listOf(babér, lencse),
            categories = setOf(Category.RICE, Category.VEGETABLE_STEW),
            updatedAt = tuesday,
        )

        save(changed)

        assertThat(find(recipe.id)).isEqualTo(changed)
        assertThat(countRows("recipe_ingredients")).isEqualTo(2)
        assertThat(countRows("recipe_categories")).isEqualTo(2)
    }

    @Test
    fun `accented letters are sorted in Hungarian order`() {
        listOf("Bableves", "Almás pite", "Áfonyás muffin").forEach { save(recipe(name = it)) }

        assertThat(summaries().map { it.name }).containsExactly("Áfonyás muffin", "Almás pite", "Bableves")
    }

    @Test
    fun `the double letter cs comes after c`() {
        listOf("Csirkepaprikás", "Cukkinis tészta").forEach { save(recipe(name = it)) }

        assertThat(summaries().map { it.name }).containsExactly("Cukkinis tészta", "Csirkepaprikás")
    }

    @Test
    fun `recipes with the same name are sorted by created time, then by ID`() {
        val low = Uuid.parse("00000000-0000-4000-8000-000000000001")
        val high = Uuid.parse("f0000000-0000-4000-8000-000000000001")
        val middle = Uuid.parse("80000000-0000-4000-8000-000000000001")
        save(recipe(id = low, name = "Gulyásleves", createdAt = tuesday))
        save(recipe(id = high, name = "Gulyásleves", createdAt = monday))
        save(recipe(id = middle, name = "Gulyásleves", createdAt = monday))

        assertThat(summaries().map { it.id }).containsExactly(middle, high, low)
    }

    @Test
    fun `another household finds nothing`() {
        val recipe = save(recipe())
        val other = Uuid.random()

        assertThat(transactions.execute { recipes.find(recipe.id, other) }).isNull()
        assertThat(transactions.execute { recipes.findForChange(recipe.id, other) }).isNull()
        assertThat(transactions.execute { recipes.findSummaries(other) }).isEqualTo(emptyList<RecipeSummary>())
    }

    @Test
    fun `deleting a recipe leaves no line or category behind and keeps the other recipes`() {
        val line = IngredientLine("1", MeasurementUnit.PINCH, "Só")
        val deleted = save(recipe(ingredients = listOf(line), categories = setOf(Category.FISH)))
        val kept = save(recipe(ingredients = listOf(line, line), categories = setOf(Category.FISH)))

        transactions.executeWithoutResult { recipes.delete(deleted) }

        assertThat(find(deleted.id)).isNull()
        assertThat(find(kept.id)).isEqualTo(kept)
        assertThat(countRows("recipe_ingredients")).isEqualTo(2)
        assertThat(countRows("recipe_categories")).isEqualTo(1)
    }

    @Test
    fun `the database rejects texts outside their limits`() {
        val line = IngredientLine("1", MeasurementUnit.GRAM, "Só")

        listOf(
            recipe(name = ""),
            recipe(name = "a".repeat(101)),
            recipe(description = "a".repeat(5001)),
            recipe(ingredients = listOf(line.copy(quantity = ""))),
            recipe(ingredients = listOf(line.copy(quantity = "1".repeat(21)))),
            recipe(ingredients = listOf(line.copy(name = ""))),
            recipe(ingredients = listOf(line.copy(name = "a".repeat(101)))),
        ).forEach { invalid ->
            assertFailure { save(invalid) }.isInstanceOf<DataIntegrityViolationException>()
        }
        assertThat(countRows("recipes")).isEqualTo(0)
    }

    @Test
    fun `the database rejects a unit and a category outside the fixed lists`() {
        val id = UUID.fromString(save(recipe()).id.toString())

        assertFailure {
            jdbc.update("INSERT INTO recipes.recipe_ingredients VALUES (?, 0, '1', 'CLOVE', 'Fokhagyma')", id)
        }.isInstanceOf<DataIntegrityViolationException>()
        assertFailure {
            jdbc.update("INSERT INTO recipes.recipe_categories VALUES (?, 'SOUP')", id)
        }.isInstanceOf<DataIntegrityViolationException>()
    }

    private fun save(recipe: Recipe): Recipe = transactions.execute { recipes.save(recipe) }

    private fun find(id: Uuid): Recipe? = transactions.execute { recipes.find(id, household) }

    private fun summaries(): List<RecipeSummary> = transactions.execute { recipes.findSummaries(household) }

    private fun recipe(
        id: Uuid = Uuid.random(),
        name: String = "Lencseleves",
        description: String = "",
        ingredients: List<IngredientLine> = emptyList(),
        categories: Set<Category> = emptySet(),
        createdAt: Instant = monday,
    ) = Recipe(id, household, name, description, ingredients, categories, createdAt, updatedAt = createdAt)

    private fun countRows(table: String): Int =
        jdbc.queryForObject("SELECT count(*) FROM recipes.$table", Int::class.java)!!
}
