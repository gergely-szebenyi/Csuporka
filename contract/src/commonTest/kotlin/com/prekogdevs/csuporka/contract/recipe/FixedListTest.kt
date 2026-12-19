package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.SerializationException

class FixedListTest {
    @Test
    fun categoryKeysMatchTheSpec() {
        val expected = mapOf(
            Category.VEGETABLE_STEW to "\"VEGETABLE_STEW\"",
            Category.MEAT to "\"MEAT\"",
            Category.FISH to "\"FISH\"",
            Category.RICE to "\"RICE\"",
            Category.POTATO to "\"POTATO\"",
            Category.PASTA to "\"PASTA\"",
        )
        assertEquals(Category.entries.toSet(), expected.keys)
        expected.forEach { (value, json) ->
            assertEquals(json, ContractJson.encodeToString(Category.serializer(), value))
            assertEquals(value, ContractJson.decodeFromString(Category.serializer(), json))
        }
    }

    @Test
    fun unitKeysMatchTheSpec() {
        val expected = mapOf(
            MeasurementUnit.GRAM to "\"GRAM\"",
            MeasurementUnit.DECAGRAM to "\"DECAGRAM\"",
            MeasurementUnit.KILOGRAM to "\"KILOGRAM\"",
            MeasurementUnit.MILLILITER to "\"MILLILITER\"",
            MeasurementUnit.DECILITER to "\"DECILITER\"",
            MeasurementUnit.LITER to "\"LITER\"",
            MeasurementUnit.PIECE to "\"PIECE\"",
            MeasurementUnit.TABLESPOON to "\"TABLESPOON\"",
            MeasurementUnit.TEASPOON to "\"TEASPOON\"",
            MeasurementUnit.COFFEE_SPOON to "\"COFFEE_SPOON\"",
            MeasurementUnit.PINCH to "\"PINCH\"",
        )
        assertEquals(MeasurementUnit.entries.toSet(), expected.keys)
        expected.forEach { (value, json) ->
            assertEquals(json, ContractJson.encodeToString(MeasurementUnit.serializer(), value))
            assertEquals(value, ContractJson.decodeFromString(MeasurementUnit.serializer(), json))
        }
    }

    @Test
    fun keyInAnotherLetterCaseFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(MeasurementUnit.serializer(), "\"decagram\"")
        }
    }

    @Test
    fun unknownUnitFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(MeasurementUnit.serializer(), "\"gerezd\"")
        }
    }

    @Test
    fun oldHungarianCategoryKeyFails() {
        assertFailsWith<SerializationException> {
            ContractJson.decodeFromString(Category.serializer(), "\"főzelék\"")
        }
    }
}
