package com.prekogdevs.csuporka.mobile.planner

import com.prekogdevs.csuporka.mobile.domain.plan.Plan
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.datetime.LocalDate

/** The household's plan. No function throws; every failure is a [DataError]. */
internal interface PlanRepository {

    /**
     * The plan from the day [from] to the day [to], both included. Without them it is the planning
     * window, today and the six days after it, because the app learns today only from the answer.
     */
    suspend fun getPlan(from: LocalDate? = null, to: LocalDate? = null): Result<Plan, DataError>
}
