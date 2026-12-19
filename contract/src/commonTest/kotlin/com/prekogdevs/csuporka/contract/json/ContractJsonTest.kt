package com.prekogdevs.csuporka.contract.json

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

class ContractJsonTest {
    @Serializable
    private data class Sample(val names: List<String>, val note: String?)

    @Test
    fun valueIsWrittenWithEveryField() {
        assertEquals(
            """{"names":["a"],"note":"x"}""",
            ContractJson.encodeToString(Sample.serializer(), Sample(listOf("a"), "x")),
        )
    }

    @Test
    fun nullableFieldWithoutValueIsWrittenAsNull() {
        assertEquals(
            """{"names":[],"note":null}""",
            ContractJson.encodeToString(Sample.serializer(), Sample(emptyList(), null)),
        )
    }

    @Test
    fun unknownFieldIsSkipped() {
        assertEquals(
            Sample(listOf("a"), null),
            ContractJson.decodeFromString(Sample.serializer(), """{"names":["a"],"color":"red","note":null}"""),
        )
    }

    @Test
    fun missingRequiredFieldFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(Sample.serializer(), """{"note":null}""")
        }
    }

    @Test
    fun missingNullableFieldFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(Sample.serializer(), """{"names":[]}""")
        }
    }

    @Test
    fun nullInRequiredFieldFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(Sample.serializer(), """{"names":null,"note":null}""")
        }
    }
}
