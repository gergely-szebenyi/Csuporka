package com.prekogdevs.csuporka.mobile.planner

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsOnly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.recipes.recipeId
import kotlin.test.Test
import kotlinx.datetime.LocalDate

class PlannerWeekTest {

    private val lentils = RecipeSummary(recipeId(1), "Lencsefőzelék", setOf(Category.VEGETABLE_STEW, Category.MEAT))
    private val fish = RecipeSummary(recipeId(2), "Rántott hal", setOf(Category.FISH, Category.POTATO))

    @Test
    fun emptyPlan_stillHasSevenDaysFromToday() {
        val days = plan(SATURDAY).plannerDays()

        assertThat(days.map { it.date }).isEqualTo((5..11).map { LocalDate(2026, 12, it) })
        assertThat(days.mapNotNull { it.recipe }).isEqualTo(emptyList())
    }

    @Test
    fun entriesOutsideTheWindow_areNotShown() {
        val days = plan(SATURDAY, LocalDate(2026, 12, 4) to fish, LocalDate(2026, 12, 12) to fish).plannerDays()

        assertThat(days.mapNotNull { it.recipe }).isEqualTo(emptyList())
    }

    @Test
    fun recipeOnTwoDaysInARow_isContinuedOnTheSecond() {
        val days = plan(
            SATURDAY,
            SATURDAY to lentils,
            LocalDate(2026, 12, 6) to fish,
            LocalDate(2026, 12, 7) to fish,
        ).plannerDays()

        assertThat(days.filter { it.isContinued }.map { it.date }).containsExactly(LocalDate(2026, 12, 7))
    }

    @Test
    fun todaysRecipeAgainTomorrow_isContinuedTomorrow() {
        val days = plan(SATURDAY, SATURDAY to fish, LocalDate(2026, 12, 6) to fish).plannerDays()

        assertThat(days.map { it.isContinued }.take(3)).containsExactly(false, true, false)
    }

    @Test
    fun sameRecipeWithAnEmptyDayBetween_isNotContinued() {
        val days = plan(
            SATURDAY,
            LocalDate(2026, 12, 7) to fish,
            LocalDate(2026, 12, 9) to fish,
        ).plannerDays()

        assertThat(days.none { it.isContinued }).isEqualTo(true)
    }

    @Test
    fun nextWeek_startsOnTheMondayInTheList() {
        assertThat(plan(SATURDAY).plannerDays().nextWeekStart()).isEqualTo(LocalDate(2026, 12, 7))
        assertThat(plan(LocalDate(2026, 12, 6)).plannerDays().nextWeekStart()).isEqualTo(LocalDate(2026, 12, 7))
    }

    @Test
    fun todayIsMonday_hasNoNextWeek() {
        assertThat(plan(LocalDate(2026, 12, 7)).plannerDays().nextWeekStart()).isNull()
    }

    @Test
    fun weekAcrossNewYear_countsOnInTheNextYear() {
        val days = plan(LocalDate(2026, 12, 30)).plannerDays()

        assertThat(days.last().date).isEqualTo(LocalDate(2027, 1, 5))
        assertThat(days.nextWeekStart()).isEqualTo(LocalDate(2027, 1, 4))
    }

    @Test
    fun variety_tellsCoveredFromMissing() {
        val variety = plan(SATURDAY, SATURDAY to lentils, LocalDate(2026, 12, 8) to fish).plannerDays().variety()

        assertThat(variety.keys.toList()).isEqualTo(Category.entries.toList())
        assertThat(variety.filterValues { it == VarietyMark.MISSING }.keys).containsOnly(Category.RICE, Category.PASTA)
        assertThat(variety.values.count { it == VarietyMark.COVERED }).isEqualTo(4)
    }

    @Test
    fun nothingPlanned_marksNothingAsMissing() {
        assertThat(plan(SATURDAY).plannerDays().variety().values.toSet()).containsOnly(VarietyMark.NOT_PLANNED)
    }

    @Test
    fun plannedRecipeWithoutCategories_leavesAllSixMissing() {
        val plain = RecipeSummary(recipeId(3), "Maradék", emptySet())

        assertThat(plan(SATURDAY, SATURDAY to plain).plannerDays().variety().values.toSet())
            .containsOnly(VarietyMark.MISSING)
    }
}
