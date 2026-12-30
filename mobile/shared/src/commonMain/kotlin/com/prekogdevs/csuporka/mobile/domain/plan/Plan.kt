package com.prekogdevs.csuporka.mobile.domain.plan

import kotlinx.datetime.LocalDate

/**
 * The household's plan for a range of days.
 *
 * @property today the backend's current day. The app never takes it from the device's clock.
 * @property entries the planned days of the range by date; a day without a recipe has no entry.
 */
data class Plan(val today: LocalDate, val entries: List<PlanEntry>)
