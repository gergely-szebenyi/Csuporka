package com.prekogdevs.csuporka.contract.json

import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/** Writes and reads a calendar day only as `YYYY-MM-DD`, such as `2026-12-18`. */
public object LocalDateSerializer : KSerializer<LocalDate> {
    private val format = LocalDate.Format {
        year()
        char('-')
        monthNumber()
        char('-')
        day()
    }

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.prekogdevs.csuporka.contract.LocalDate", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDate) {
        encoder.encodeString(format.format(value))
    }

    override fun deserialize(decoder: Decoder): LocalDate {
        val text = decoder.decodeString()
        return try {
            format.parse(text)
        } catch (e: IllegalArgumentException) {
            throw SerializationException("Calendar day is not in the form YYYY-MM-DD", e)
        }
    }
}
