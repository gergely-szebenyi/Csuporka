package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.runtime.Composable
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.date_full
import com.prekogdevs.csuporka.mobile.resources.date_months
import com.prekogdevs.csuporka.mobile.resources.date_months_short
import com.prekogdevs.csuporka.mobile.resources.date_range_one_month
import com.prekogdevs.csuporka.mobile.resources.date_range_two_months
import com.prekogdevs.csuporka.mobile.resources.date_weekdays
import com.prekogdevs.csuporka.mobile.resources.date_weekdays_short
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

// The names come from the string resources and not from the platform, so both platforms show the
// same text.

/** Such as "Szombat, december 5.". */
@Composable
internal fun fullDate(date: LocalDate): String = stringResource(
    Res.string.date_full,
    stringArrayResource(Res.array.date_weekdays)[date.dayOfWeek.ordinal],
    stringArrayResource(Res.array.date_months)[date.month.ordinal],
    date.day,
)

/** Such as "Szo". */
@Composable
internal fun weekdayShort(date: LocalDate): String =
    stringArrayResource(Res.array.date_weekdays_short)[date.dayOfWeek.ordinal]

/** Such as "Szombat". */
@Composable
internal fun weekdayFull(date: LocalDate): String = stringArrayResource(Res.array.date_weekdays)[date.dayOfWeek.ordinal]

/** The week that starts on [monday], such as "dec. 7–13." or "dec. 28. – jan. 3.". */
@Composable
internal fun weekRange(monday: LocalDate): String = dateRange(monday, monday.plus(6, DateTimeUnit.DAY))

/** The days [from]–[to], less than a year apart, such as "dec. 5–11." or "dec. 28. – jan. 3.". */
@Composable
internal fun dateRange(from: LocalDate, to: LocalDate): String {
    val months = stringArrayResource(Res.array.date_months_short)
    val month = months[from.month.ordinal]
    return if (from.month == to.month) {
        stringResource(Res.string.date_range_one_month, month, from.day, to.day)
    } else {
        stringResource(Res.string.date_range_two_months, month, from.day, months[to.month.ordinal], to.day)
    }
}
