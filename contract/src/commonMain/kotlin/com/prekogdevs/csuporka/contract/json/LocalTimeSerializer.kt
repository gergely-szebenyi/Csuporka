package com.prekogdevs.csuporka.contract.json

import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.char
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Writes and reads a time of day only as `HH:mm` on a 24-hour clock, such as `10:00`. Seconds are
 * never written, and a text with seconds does not read.
 */
public object LocalTimeSerializer : KSerializer<LocalTime> {
    private val format = LocalTime.Format {
        hour()
        char(':')
        minute()
    }

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.prekogdevs.csuporka.contract.LocalTime", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalTime) {
        encoder.encodeString(format.format(value))
    }

    override fun deserialize(decoder: Decoder): LocalTime {
        val text = decoder.decodeString()
        return try {
            format.parse(text)
        } catch (e: IllegalArgumentException) {
            throw SerializationException("Time of day is not in the form HH:mm", e)
        }
    }
}
