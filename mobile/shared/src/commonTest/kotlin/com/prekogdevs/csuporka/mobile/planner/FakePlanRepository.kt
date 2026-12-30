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

/** Answers with the plan it is given. While [hold] is set, a call waits for it to complete. */
internal class FakePlanRepository : PlanRepository {

    var plan: Result<Plan, DataError> = Result.Success(plan(SATURDAY))
    var hold: CompletableDeferred<Unit>? = null

    var calls = 0
        private set

    override suspend fun getPlan(from: LocalDate?, to: LocalDate?): Result<Plan, DataError> {
        calls++
        val answer = plan
        hold?.await()
        return answer
    }
}

/** Today in Figma 2.1. */
internal val SATURDAY = LocalDate(2026, 12, 5)

internal fun plan(today: LocalDate, vararg entries: Pair<LocalDate, RecipeSummary>) =
    Plan(today, entries.map { (date, recipe) -> PlanEntry(PlanEntryId(Uuid.NIL), date, recipe) })
