package com.prekogdevs.csuporka.contract.json

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlinx.serialization.SerializationException

class InstantSerializerTest {
    private fun write(value: Instant) = ContractJson.encodeToString(InstantSerializer, value)
    private fun read(text: String) = ContractJson.decodeFromString(InstantSerializer, "\"$text\"")

    @Test
    fun finerPrecisionIsCutToMilliseconds() {
        assertEquals("\"2026-12-18T09:15:30.123Z\"", write(Instant.parse("2026-12-18T09:15:30.123456789Z")))
    }

    @Test
    fun precisionIsCutNotRounded() {
        assertEquals("\"2026-12-18T09:15:30.123Z\"", write(Instant.parse("2026-12-18T09:15:30.123999Z")))
    }

    @Test
    fun wholeSecondHasThreeDigits() {
        assertEquals("\"2026-12-18T09:15:30.000Z\"", write(Instant.parse("2026-12-18T09:15:30Z")))
    }

    @Test
    fun timeAfterOneInBudapestIsWrittenInUtc() {
        // 10:15:30.123 Budapest time (UTC+1 in December)
        assertEquals("\"2026-12-18T09:15:30.123Z\"", write(Instant.parse("2026-12-18T10:15:30.123+01:00")))
    }

    @Test
    fun writtenFormIsReadBack() {
        assertEquals(Instant.parse("2026-12-18T09:15:30.123Z"), read("2026-12-18T09:15:30.123Z"))
    }

    @Test
    fun timestampWithoutMillisecondsFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T09:15:30Z") }
    }

    @Test
    fun timestampWithOffsetFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T10:15:30.123+01:00") }
    }

    @Test
    fun timestampWithSixDigitsFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T09:15:30.123456Z") }
    }

    @Test
    fun timestampWithoutZoneFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T09:15:30.123") }
    }

    @Test
    fun timestampWithAnotherLastLetterFails() {
        assertFailsWith<SerializationException> { read("2026-12-18T09:15:30.123A") }
    }

    @Test
    fun timestampThatDoesNotExistFails() {
        assertFailsWith<SerializationException> { read("2026-02-30T09:15:30.123Z") }
    }
}
