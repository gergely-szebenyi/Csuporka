package com.prekogdevs.csuporka.contract.json

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerializationException

class LocalTimeSerializerTest {
    private fun read(text: String) = ContractJson.decodeFromString(LocalTimeSerializer, "\"$text\"")

    @Test
    fun timeOfDayIsWrittenAsHoursAndMinutes() {
        assertEquals("\"10:00\"", ContractJson.encodeToString(LocalTimeSerializer, LocalTime(10, 0)))
    }

    @Test
    fun afternoonUsesTwentyFourHourClock() {
        assertEquals("\"17:05\"", ContractJson.encodeToString(LocalTimeSerializer, LocalTime(17, 5)))
    }

    @Test
    fun writtenFormIsReadBack() {
        assertEquals(LocalTime(10, 0), read("10:00"))
    }

    @Test
    fun timeOfDayWithSecondsFails() {
        assertFailsWith<SerializationException> { read("10:00:00") }
    }

    @Test
    fun missingLeadingZeroFails() {
        assertFailsWith<SerializationException> { read("9:00") }
    }

    @Test
    fun timeThatDoesNotExistFails() {
        assertFailsWith<SerializationException> { read("24:00") }
    }
}
