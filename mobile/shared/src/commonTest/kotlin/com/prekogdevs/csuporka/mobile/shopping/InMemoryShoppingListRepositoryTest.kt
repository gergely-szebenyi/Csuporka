package com.prekogdevs.csuporka.mobile.shopping

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.extracting
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingItem
import com.prekogdevs.csuporka.mobile.domain.shopping.ShoppingList
import com.prekogdevs.csuporka.mobile.planner.FakePlanRepository
import com.prekogdevs.csuporka.mobile.planner.InMemoryPlanRepository
import com.prekogdevs.csuporka.mobile.recipes.InMemoryRecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class InMemoryShoppingListRepositoryTest {

    private val recipes = InMemoryRecipeRepository()
    private val plans = InMemoryPlanRepository(
        recipes = recipes,
        clock = object : Clock {
            override fun now() = Instant.parse("2026-12-05T10:00:00Z")
        },
    )
    private val repository = InMemoryShoppingListRepository(plans, recipes)

    private suspend fun list(): ShoppingList {
        val result = repository.getShoppingList()
        assertThat(result).isInstanceOf<Result.Success<ShoppingList>>()
        return (result as Result.Success).data
    }

    @Test
    fun list_holdsThePlannedRecipesOfTheWindow_eachOnce() = runTest {
        val list = list()

        assertThat(list.from).isEqualTo(LocalDate(2026, 12, 5))
        assertThat(list.to).isEqualTo(LocalDate(2026, 12, 11))
        assertThat(list.recipes.map { recipe -> recipe.name to recipe.days.map { it.day } }).containsExactly(
            "Lencsefőzelék fasírttal" to listOf(5),
            "Rántott hal krumplipürével" to listOf(6, 7),
            "Paprikás csirke nokedlivel" to listOf(8),
            "Rakott krumpli" to listOf(10),
        )
        val lentils = sampleRecipes.first { it.name == "Lencsefőzelék fasírttal" }
        assertThat(
            list.items.filterIsInstance<ShoppingItem.FromRecipe>().filter { it.recipeId == lentils.id }.map { it.ingredient },
        ).isEqualTo(lentils.ingredients)
    }

    @Test
    fun loadingAgain_keepsTheItemsAndTheirCheckMarks() = runTest {
        val first = list().items.first()
        repository.setChecked(first.id, true)
        val checked = list()

        assertThat(checked.items.first().id).isEqualTo(first.id)
        assertThat(checked.items.first().checked).isTrue()
        assertThat(list()).isEqualTo(checked)
    }

    @Test
    fun changedRecipe_getsNewItemsOnlyForItsChangedIngredients() = runTest {
        val lentils = sampleRecipes.first { it.name == "Lencsefőzelék fasírttal" }
        val before = list().items
        before.take(2).forEach { repository.setChecked(it.id, true) }
        val ingredients = lentils.ingredients.toMutableList().also { it[1] = it[1].copy(quantity = "9") }
        recipes.updateRecipe(lentils.id, RecipeDraft(lentils.name, lentils.description, ingredients, lentils.categories))

        val after = list().items

        assertThat(after[0].checked).isTrue()
        assertThat(after[1].checked).isEqualTo(false)
        assertThat(after.drop(2).map { it.id }).isEqualTo(before.drop(2).map { it.id })
    }

    @Test
    fun deletedRecipe_leavesTheList_andManualItemsStay() = runTest {
        repository.addManualItem("2 csomag WC-papír")
        sampleRecipes.forEach { recipes.deleteRecipe(it.id) }

        val list = list()

        assertThat(list.recipes).isEmpty()
        assertThat(list.items).extracting { (it as ShoppingItem.Manual).text }.containsExactly("2 csomag WC-papír")
        repository.removeManualItems(setOf(list.items.single().id))
        assertThat(list().items).isEmpty()
    }

    @Test
    fun manualItem101_isRefused() = runTest {
        repeat(100) { repository.addManualItem("Tétel $it") }

        assertThat(repository.addManualItem("Még egy")).isEqualTo(Result.Error(DataError.LimitReached))
        assertThat(list().items.count { it is ShoppingItem.Manual }).isEqualTo(100)
    }

    @Test
    fun checkingAnItemThatIsGone_isNotFound() = runTest {
        assertThat(repository.setChecked(shoppingItemId(1), true)).isEqualTo(Result.Error(DataError.NotFound))
    }

    @Test
    fun failedPlan_failsTheList() = runTest {
        val plans = FakePlanRepository().apply { plan = Result.Error(DataError.Timeout) }

        assertThat(InMemoryShoppingListRepository(plans, recipes).getShoppingList())
            .isEqualTo(Result.Error(DataError.Timeout))
    }
}
