package com.prekogdevs.csuporka.mobile.planner

import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** Today and the six days after it can be planned. */
internal const val PLANNING_WINDOW_DAYS = 7

/** A tap on "korábbi napok" adds this many past days. */
internal const val EARLIER_DAYS = 7

/**
 * A day as the planner lists it.
 *
 * @property recipe the planned recipe; `null` on an empty day.
 * @property isContinued whether the day before it in the list has the same recipe.
 * @property isPast whether it is before today, so it can only be read.
 */
internal data class PlannerDay(
    val date: LocalDate,
    val recipe: RecipeSummary?,
    val isContinued: Boolean,
    val isPast: Boolean = false,
)

/** Which week starts at a break in the list, seen from today. */
internal enum class WeekName { OLDER, LAST, THIS, NEXT }

/** How the variety block marks a category: covered, missing, or neither while nothing is planned. */
internal enum class VarietyMark { COVERED, MISSING, NOT_PLANNED }

/**
 * The days from [from] to the end of the planning window, also those without an entry. The entries
 * before today are in [past].
 */
internal fun Plan.plannerDays(from: LocalDate = today, past: List<PlanEntry> = emptyList()): List<PlannerDay> {
    val recipes = (past.filter { it.date < today } + entries).associate { it.date to it.recipe }
    var previous: RecipeSummary? = null
    return List(from.daysUntil(today) + PLANNING_WINDOW_DAYS) { index ->
        val date = from.plus(index, DateTimeUnit.DAY)
        val recipe = recipes[date]
        PlannerDay(date, recipe, isContinued = recipe != null && recipe.id == previous?.id, isPast = date < today)
            .also { previous = recipe }
    }
}

/** The Mondays in the list that start a new week. The first day of the list never does. */
internal fun List<PlannerDay>.weekBreaks(today: LocalDate): Map<LocalDate, WeekName> {
    val thisMonday = today.minus(today.dayOfWeek.ordinal, DateTimeUnit.DAY)
    return drop(1).map { it.date }.filter { it.dayOfWeek == DayOfWeek.MONDAY }.associateWith { monday ->
        when (thisMonday.daysUntil(monday) / DAYS_IN_WEEK) {
            1 -> WeekName.NEXT
            0 -> WeekName.THIS
            -1 -> WeekName.LAST
            else -> WeekName.OLDER
        }
    }
}

private const val DAYS_IN_WEEK = 7

/** The seven days that the header describes while [first] is the first day on the screen. */
internal fun List<PlannerDay>.headerDays(first: LocalDate, today: LocalDate): List<PlannerDay> {
    val from = minOf(first, today)
    return dropWhile { it.date < from }.take(PLANNING_WINDOW_DAYS)
}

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
