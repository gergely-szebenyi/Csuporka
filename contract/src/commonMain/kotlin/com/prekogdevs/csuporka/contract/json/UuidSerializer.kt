package com.prekogdevs.csuporka.contract.json

import kotlin.uuid.Uuid
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * Writes a UUID in lowercase canonical form (8-4-4-4-12 hexadecimal digits with hyphens). Reads the
 * canonical form in any letter case.
 */
public object UuidSerializer : KSerializer<Uuid> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.prekogdevs.csuporka.contract.Uuid", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Uuid) {
        encoder.encodeString(value.toHexDashString())
    }

    override fun deserialize(decoder: Decoder): Uuid {
        val text = decoder.decodeString()
        return try {
            Uuid.parseHexDash(text)
        } catch (e: IllegalArgumentException) {
            throw SerializationException("UUID is not in canonical form", e)
        }
    }
}
