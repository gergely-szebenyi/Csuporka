package com.prekogdevs.csuporka.mobile.planner

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsOnly
import assertk.assertions.isEqualTo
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
        assertThat(plan(SATURDAY).plannerDays().weekBreaks(SATURDAY)).isEqualTo(mapOf(LocalDate(2026, 12, 7) to WeekName.NEXT))
        val sunday = LocalDate(2026, 12, 6)
        assertThat(plan(sunday).plannerDays().weekBreaks(sunday)).isEqualTo(mapOf(LocalDate(2026, 12, 7) to WeekName.NEXT))
    }

    @Test
    fun todayIsMonday_hasNoNextWeek() {
        val monday = LocalDate(2026, 12, 7)
        assertThat(plan(monday).plannerDays().weekBreaks(monday)).isEqualTo(emptyMap())
    }

    @Test
    fun weekAcrossNewYear_countsOnInTheNextYear() {
        val days = plan(LocalDate(2026, 12, 30)).plannerDays()

        assertThat(days.last().date).isEqualTo(LocalDate(2027, 1, 5))
        assertThat(days.weekBreaks(LocalDate(2026, 12, 30)).keys).containsOnly(LocalDate(2027, 1, 4))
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

    @Test
    fun pastDays_comeBeforeToday_andOnlyTheyArePast() {
        val from = LocalDate(2026, 11, 28)
        val past = plan(SATURDAY, LocalDate(2026, 12, 3) to fish).entries
        val days = plan(SATURDAY, SATURDAY to lentils).plannerDays(from, past)

        assertThat(days.size).isEqualTo(14)
        assertThat(days.first().date).isEqualTo(from)
        assertThat(days.filter { it.isPast }.map { it.date }.last()).isEqualTo(LocalDate(2026, 12, 4))
        assertThat(days.filter { it.recipe != null }.map { it.date }).containsExactly(LocalDate(2026, 12, 3), SATURDAY)
    }

    @Test
    fun weekBreaks_nameTheWeeksSeenFromToday() {
        val days = plan(SATURDAY).plannerDays(from = LocalDate(2026, 11, 14))

        assertThat(days.weekBreaks(SATURDAY)).isEqualTo(
            mapOf(
                LocalDate(2026, 11, 16) to WeekName.OLDER,
                LocalDate(2026, 11, 23) to WeekName.LAST,
                LocalDate(2026, 11, 30) to WeekName.THIS,
                LocalDate(2026, 12, 7) to WeekName.NEXT,
            ),
        )
    }

    @Test
    fun header_describesSevenDaysFromTheFirstOnTheScreen_butNeverFromAfterToday() {
        val days = plan(SATURDAY).plannerDays(from = LocalDate(2026, 11, 28))

        fun range(first: LocalDate) = days.headerDays(first, SATURDAY).run { first().date to last().date }
        assertThat(range(LocalDate(2026, 11, 28))).isEqualTo(LocalDate(2026, 11, 28) to LocalDate(2026, 12, 4))
        assertThat(range(LocalDate(2026, 12, 2))).isEqualTo(LocalDate(2026, 12, 2) to LocalDate(2026, 12, 8))
        assertThat(range(LocalDate(2026, 12, 9))).isEqualTo(SATURDAY to LocalDate(2026, 12, 11))
    }
}
