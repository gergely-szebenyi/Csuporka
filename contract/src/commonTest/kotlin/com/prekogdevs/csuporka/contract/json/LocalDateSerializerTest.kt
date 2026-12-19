package com.prekogdevs.csuporka.contract.json

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerializationException

class LocalDateSerializerTest {
    private fun read(text: String) = ContractJson.decodeFromString(LocalDateSerializer, "\"$text\"")

    @Test
    fun calendarDayIsWrittenAsIsoDate() {
        assertEquals("\"2026-12-18\"", ContractJson.encodeToString(LocalDateSerializer, LocalDate(2026, 12, 18)))
    }

    @Test
    fun writtenFormIsReadBack() {
        assertEquals(LocalDate(2026, 12, 18), read("2026-12-18"))
    }

    @Test
    fun calendarDayWithTimeFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T00:00") }
    }

    @Test
    fun dayThatDoesNotExistFails() {
        assertFailsWith<SerializationException> { read("2026-02-30") }
    }

    @Test
    fun otherOrderFails() {
        assertFailsWith<SerializationException> { read("18-12-2026") }
    }

    @Test
    fun missingLeadingZeroFails() {
        assertFailsWith<SerializationException> { read("2026-1-05") }
    }
}
