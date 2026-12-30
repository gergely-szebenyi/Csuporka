package com.prekogdevs.csuporka.mobile.shopping

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import kotlin.test.Test
import kotlinx.datetime.LocalDate

class ShoppingDaysTest {

    private fun december(day: Int) = LocalDate(2026, 12, day)

    @Test
    fun daysInARow_areJoined_andOthersAreNot() {
        assertThat(dayRuns(listOf(5, 6, 7, 9, 11).map(::december))).containsExactly(
            december(5) to december(7),
            december(9) to december(9),
            december(11) to december(11),
        )
    }

    @Test
    fun aRunCrossesTheEndOfTheYear() {
        assertThat(dayRuns(listOf(december(31), LocalDate(2027, 1, 1))))
            .containsExactly(december(31) to LocalDate(2027, 1, 1))
    }

    @Test
    fun noDays_haveNoRuns() {
        assertThat(dayRuns(emptyList())).isEmpty()
    }
}
