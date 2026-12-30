package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.runtime.Composable
import com.prekogdevs.csuporka.mobile.planner.weekdayFull
import com.prekogdevs.csuporka.mobile.planner.weekdayShort
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Joins days that follow each other: the first and the last day of each run. [days] are in order. */
internal fun dayRuns(days: List<LocalDate>): List<Pair<LocalDate, LocalDate>> =
    days.fold(emptyList()) { runs, day ->
        val last = runs.lastOrNull()
        if (last != null && last.second.plus(1, DateTimeUnit.DAY) == day) {
            runs.dropLast(1) + (last.first to day)
        } else {
            runs + (day to day)
        }
    }

/** The days in the margin, such as "Szo", "V–H" or "H, Sze". */
@Composable
internal fun shortDays(days: List<LocalDate>): String {
    val runs = dayRuns(days).map { (first, last) ->
        if (first == last) weekdayShort(first) else "${weekdayShort(first)}–${weekdayShort(last)}"
    }
    return runs.joinToString()
}

/** The same days for a screen reader, such as "Vasárnap, Hétfő". */
@Composable
internal fun spokenDays(days: List<LocalDate>): String {
    val names = days.map { weekdayFull(it) }
    return names.joinToString()
}
