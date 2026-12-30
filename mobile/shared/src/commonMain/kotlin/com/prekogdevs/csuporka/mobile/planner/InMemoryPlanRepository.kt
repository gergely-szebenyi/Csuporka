package com.prekogdevs.csuporka.mobile.planner

import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntryId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.map
import com.prekogdevs.csuporka.mobile.recipes.RecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/**
 * Stands in for the backend so that the planner can be tried: the days of Figma 2.1 and 2.2
 * around today, with the recipes of [recipes]. A recipe deleted there leaves the plan too.
 *
 * It plays the backend's part, so it is the only place that asks [clock] for the day.
 * `app-planner-connect` replaces it with the real repository and deletes it.
 */
internal class InMemoryPlanRepository(
    private val recipes: RecipeRepository,
    private val clock: Clock,
) : PlanRepository {

    override suspend fun getPlan(from: LocalDate?, to: LocalDate?): Result<Plan, DataError> {
        val today = clock.todayIn(TimeZoneContext.System.get("Europe/Budapest"))
        val days = (from ?: today)..(to ?: today.plus(PLANNING_WINDOW_DAYS - 1, DateTimeUnit.DAY))
        return recipes.getRecipes().map { household ->
            Plan(
                today = today,
                entries = sampleWeek.mapNotNull { (daysAhead, recipeId) ->
                    val date = today.plus(daysAhead, DateTimeUnit.DAY)
                    val recipe = household.find { it.id == recipeId }
                    if (recipe == null || date !in days) null else PlanEntry(sampleEntryId(daysAhead), date, recipe)
                },
            )
        }
    }
}

/** The planned recipe by the number of days after today; past days are negative. */
private val sampleWeek: List<Pair<Int, RecipeId>> = listOf(
    -7 to "Gulyásleves",
    -6 to "Gulyásleves",
    -5 to "Spenótfőzelék tükörtojással",
    -3 to "Sajtos tészta",
    -2 to "Tejfölös hal",
    -1 to "Rizibizi csirkemellel",
    0 to "Lencsefőzelék fasírttal",
    1 to "Rántott hal krumplipürével",
    2 to "Rántott hal krumplipürével",
    3 to "Paprikás csirke nokedlivel",
    5 to "Rakott krumpli",
).map { (daysAhead, name) -> daysAhead to sampleRecipes.first { it.name == name }.id }

private fun sampleEntryId(daysAhead: Int) =
    PlanEntryId(Uuid.parse("00000000-0000-4000-9000-${(daysAhead + EARLIER_DAYS).toString().padStart(12, '0')}"))
