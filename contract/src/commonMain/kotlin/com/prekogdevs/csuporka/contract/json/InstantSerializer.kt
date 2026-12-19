package com.prekogdevs.csuporka.contract.json

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Writes a timestamp in UTC with exactly three digits of milliseconds and a `Z` suffix, such as
 * `2026-12-18T09:15:30.123Z`, cutting any finer precision. Reads only that form.
 */
public object InstantSerializer : KSerializer<Instant> {
    private val utcDateTime = LocalDateTime.Format {
        date(LocalDate.Formats.ISO)
        char('T')
        hour()
        char(':')
        minute()
        char(':')
        second()
        char('.')
        secondFraction(3)
    }

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.prekogdevs.csuporka.contract.Instant", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) {
        val millis = Instant.fromEpochMilliseconds(value.toEpochMilliseconds())
        encoder.encodeString(millis.toLocalDateTime(TimeZone.UTC).format(utcDateTime) + "Z")
    }

    override fun deserialize(decoder: Decoder): Instant {
        val text = decoder.decodeString()
        if (!text.endsWith("Z")) throw SerializationException("Timestamp is not in UTC with a Z suffix")
        return try {
            utcDateTime.parse(text.dropLast(1)).toInstant(TimeZone.UTC)
        } catch (e: IllegalArgumentException) {
            throw SerializationException("Timestamp is not in the form yyyy-MM-ddTHH:mm:ss.SSSZ", e)
        }
    }
}
