package com.prekogdevs.csuporka.mobile.planner

import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Today and the six days after it can be planned. */
internal const val PLANNING_WINDOW_DAYS = 7

/**
 * A day as the planner lists it.
 *
 * @property recipe the planned recipe; `null` on an empty day.
 * @property isContinued whether the day before it in the list has the same recipe.
 */
internal data class PlannerDay(val date: LocalDate, val recipe: RecipeSummary?, val isContinued: Boolean)

/** How the variety block marks a category: covered, missing, or neither while nothing is planned. */
internal enum class VarietyMark { COVERED, MISSING, NOT_PLANNED }

/** The seven days of the planning window, also those without an entry. */
internal fun Plan.plannerDays(): List<PlannerDay> {
    val recipes = entries.associate { it.date to it.recipe }
    var previous: RecipeSummary? = null
    return List(PLANNING_WINDOW_DAYS) { daysAhead ->
        val date = today.plus(daysAhead, DateTimeUnit.DAY)
        val recipe = recipes[date]
        PlannerDay(date, recipe, isContinued = recipe != null && recipe.id == previous?.id)
            .also { previous = recipe }
    }
}

/** The Monday in the list that starts a new week; `null` when the first day is a Monday. */
internal fun List<PlannerDay>.nextWeekStart(): LocalDate? =
    drop(1).firstOrNull { it.date.dayOfWeek == DayOfWeek.MONDAY }?.date

/** Which categories the planned recipes of these days have, in the categories' own order. */
internal fun List<PlannerDay>.variety(): Map<Category, VarietyMark> {
    val planned = mapNotNull { it.recipe }
    val covered = planned.flatMap { it.categories }.toSet()
    return Category.entries.associateWith { category ->
        when {
            planned.isEmpty() -> VarietyMark.NOT_PLANNED
            category in covered -> VarietyMark.COVERED
            else -> VarietyMark.MISSING
        }
    }
}
