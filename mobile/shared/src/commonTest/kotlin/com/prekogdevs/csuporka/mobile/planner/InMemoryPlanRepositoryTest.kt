package com.prekogdevs.csuporka.mobile.planner

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.recipes.FakeRecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.InMemoryRecipeRepository
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class InMemoryPlanRepositoryTest {

    private val recipes = InMemoryRecipeRepository()

    private fun repository(now: String = "2026-12-05T10:00:00Z") = InMemoryPlanRepository(
        recipes = recipes,
        clock = object : Clock {
            override fun now() = Instant.parse(now)
        },
    )

    private fun Result<Plan, DataError>.plan(): Plan {
        assertThat(this).isInstanceOf<Result.Success<Plan>>()
        return (this as Result.Success).data
    }

    @Test
    fun withoutDates_itGivesThePlanningWindow() = runTest {
        val plan = repository().getPlan().plan()

        assertThat(plan.today).isEqualTo(LocalDate(2026, 12, 5))
        assertThat(plan.entries.map { it.date.day }).containsExactly(5, 6, 7, 8, 10)
        assertThat(plan.entries.first().recipe.name).isEqualTo("Lencsefőzelék fasírttal")
    }

    @Test
    fun withDates_itGivesOnlyThoseDays() = runTest {
        val plan = repository().getPlan(LocalDate(2026, 12, 6), LocalDate(2026, 12, 8)).plan()

        assertThat(plan.today).isEqualTo(LocalDate(2026, 12, 5))
        assertThat(plan.entries.map { it.date.day }).containsExactly(6, 7, 8)
    }

    @Test
    fun todayIsTheDayInBudapest() = runTest {
        assertThat(repository(now = "2026-12-05T23:30:00Z").getPlan().plan().today).isEqualTo(LocalDate(2026, 12, 6))
    }

    @Test
    fun deletedRecipe_leavesThePlan() = runTest {
        val repository = repository()
        val fish = repository.getPlan().plan().entries[1].recipe

        recipes.deleteRecipe(fish.id)

        assertThat(repository.getPlan().plan().entries.map { it.date.day }).containsExactly(5, 8, 10)
    }

    @Test
    fun failureOfTheRecipes_isPassedOn() = runTest {
        val failing = FakeRecipeRepository().apply { recipes = Result.Error(DataError.NoConnection) }

        assertThat(InMemoryPlanRepository(failing, Clock.System).getPlan())
            .isEqualTo(Result.Error(DataError.NoConnection))
    }

    @Test
    fun thePlan_waitsForTheRecipes() = runTest(UnconfinedTestDispatcher()) {
        val hold = CompletableDeferred<Unit>()
        val slow = FakeRecipeRepository().also { it.hold = hold }
        val loading = async { InMemoryPlanRepository(slow, Clock.System).getPlan() }
        assertThat(loading.isCompleted).isFalse()
        hold.complete(Unit)
        assertThat(loading.await().plan().entries).isEqualTo(emptyList())
    }

    @Test
    fun pastDays_areThoseOfFigma_andOlderOnesAreEmpty() = runTest {
        val past = repository().getPlan(LocalDate(2026, 11, 28), LocalDate(2026, 12, 4)).plan()
        assertThat(past.entries.map { it.date.day }).containsExactly(28, 29, 30, 2, 3, 4)
        assertThat(past.entries.first().recipe.name).isEqualTo("Gulyásleves")

        assertThat(repository().getPlan(LocalDate(2026, 11, 21), LocalDate(2026, 11, 27)).plan().entries.size).isEqualTo(0)
    }
}
