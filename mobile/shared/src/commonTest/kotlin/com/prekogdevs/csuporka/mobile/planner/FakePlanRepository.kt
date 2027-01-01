package com.prekogdevs.csuporka.mobile.planner

import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntry
import com.prekogdevs.csuporka.mobile.domain.plan.PlanEntryId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.uuid.Uuid
import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.LocalDate

/** Answers with the plan it is given. While [hold] is set, a call waits for it; one with dates also for [holdPast]. */
internal class FakePlanRepository : PlanRepository {

    var plan: Result<Plan, DataError> = Result.Success(plan(SATURDAY))
    /** The answer to a call with dates; without one it is [plan]. */
    var past: Result<Plan, DataError>? = null
    var hold: CompletableDeferred<Unit>? = null
    var holdPast: CompletableDeferred<Unit>? = null
    val ranges = mutableListOf<Pair<LocalDate, LocalDate>>()

    var calls = 0
        private set

    override suspend fun getPlan(from: LocalDate?, to: LocalDate?): Result<Plan, DataError> {
        calls++
        if (from != null && to != null) ranges += from to to
        val answer = past?.takeIf { from != null } ?: plan
        hold?.await()
        if (from != null) holdPast?.await()
        return answer
    }
}

/** Today in Figma 2.1. */
internal val SATURDAY = LocalDate(2026, 12, 5)

internal fun plan(today: LocalDate, vararg entries: Pair<LocalDate, RecipeSummary>) =
    Plan(today, entries.map { (date, recipe) -> PlanEntry(PlanEntryId(Uuid.NIL), date, recipe) })
