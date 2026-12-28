package com.prekogdevs.csuporka.backend.common.json

import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import tools.jackson.core.JsonGenerator
import tools.jackson.core.JsonParser
import tools.jackson.core.JsonToken
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.SerializationContext
import tools.jackson.databind.deser.std.StdDeserializer
import tools.jackson.databind.ser.std.StdSerializer

/** Writes a value as the JSON string the contract's [serializer] produces. */
internal class ContractValueSerializer<T : Any>(
    type: Class<T>,
    private val serializer: KSerializer<T>,
) : StdSerializer<T>(type) {

    override fun serialize(value: T, gen: JsonGenerator, ctxt: SerializationContext) {
        gen.writeString(ContractJson.encodeToJsonElement(serializer, value).jsonPrimitive.content)
    }
}

/**
 * Reads a JSON string with the contract's [serializer]. Any other token, or a string the contract
 * does not accept, fails as unreadable input.
 */
internal class ContractValueDeserializer<T : Any>(
    private val type: Class<T>,
    private val serializer: KSerializer<T>,
) : StdDeserializer<T>(type) {

    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): T {
        if (!p.hasToken(JsonToken.VALUE_STRING)) {
            @Suppress("UNCHECKED_CAST")
            return ctxt.handleUnexpectedToken(type, p) as T
        }
        val text = p.valueAsString
        return try {
            ContractJson.decodeFromJsonElement(serializer, JsonPrimitive(text))
        } catch (e: SerializationException) {
            throw ctxt.weirdStringException(text, type, "not in the contract's format")
        }
    }
}
