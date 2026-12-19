package com.prekogdevs.csuporka.contract.json

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid
import kotlinx.serialization.SerializationException

class UuidSerializerTest {
    private val lower = "3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b"

    private fun read(text: String) = ContractJson.decodeFromString(UuidSerializer, "\"$text\"")

    @Test
    fun uuidIsWrittenInLowercaseCanonicalForm() {
        assertEquals("\"$lower\"", ContractJson.encodeToString(UuidSerializer, Uuid.parse(lower)))
    }

    @Test
    fun uppercaseUuidIsReadAndWrittenInLowercase() {
        val value = read(lower.uppercase())
        assertEquals(Uuid.parse(lower), value)
        assertEquals("\"$lower\"", ContractJson.encodeToString(UuidSerializer, value))
    }

    @Test
    fun textThatIsNotAUuidFails() {
        assertFailsWith<SerializationException> { read("not-a-uuid") }
    }

    @Test
    fun uuidWithoutDashesFails() {
        assertFailsWith<SerializationException> { read(lower.replace("-", "")) }
    }
}
