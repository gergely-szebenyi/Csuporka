package com.prekogdevs.csuporka.mobile.domain.plan

import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import kotlinx.datetime.LocalDate

/**
 * One day's plan entry, as `openspec/specs/contract/domain-plan/spec.md`, requirement "Plan
 * entries", defines.
 *
 * @property date the calendar day, without a time of day.
 * @property recipe the planned recipe of the same household.
 */
data class PlanEntry(val id: PlanEntryId, val date: LocalDate, val recipe: RecipeSummary)
