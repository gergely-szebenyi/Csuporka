package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.json.ContractJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.serialization.SerializationException

class RecipeDtoTest {
    private val firstId = Uuid.parse("3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b")
    private val secondId = Uuid.parse("9c1d2e3f-4a5b-4c6d-8e7f-0a1b2c3d4e5f")

    private val ingredientsJson =
        """[{"quantity":"1/2","unit":"KILOGRAM","name":"marhalábszár"},""" +
            """{"quantity":"2","unit":"PIECE","name":"vöröshagyma"}]"""
    private val ingredients = listOf(
        IngredientLineDto(quantity = "1/2", unit = MeasurementUnit.KILOGRAM, name = "marhalábszár"),
        IngredientLineDto(quantity = "2", unit = MeasurementUnit.PIECE, name = "vöröshagyma"),
    )

    private val request = RecipeRequestDto(
        name = "Gulyásleves",
        description = "Lassan főzve.",
        ingredients = ingredients,
        categories = listOf(Category.MEAT),
    )
    private val requestJson =
        """{"name":"Gulyásleves","description":"Lassan főzve.","ingredients":$ingredientsJson,"categories":["MEAT"]}"""

    private val emptyRequest = RecipeRequestDto(
        name = "Bableves",
        description = "",
        ingredients = emptyList(),
        categories = emptyList(),
    )
    private val emptyRequestJson = """{"name":"Bableves","description":"","ingredients":[],"categories":[]}"""

    private val recipe = RecipeDto(
        id = firstId,
        name = "Gulyásleves",
        description = "Lassan főzve.",
        ingredients = ingredients,
        categories = listOf(Category.MEAT, Category.POTATO),
        createdAt = Instant.parse("2026-12-18T09:15:30.123Z"),
        updatedAt = Instant.parse("2026-12-19T10:00:00Z"),
    )
    private val recipeJson =
        """{"id":"3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b","name":"Gulyásleves","description":"Lassan főzve.",""" +
            """"ingredients":$ingredientsJson,"categories":["MEAT","POTATO"],""" +
            """"createdAt":"2026-12-18T09:15:30.123Z","updatedAt":"2026-12-19T10:00:00.000Z"}"""

    private val list = RecipeListDto(
        recipes = listOf(
            RecipeSummaryDto(id = firstId, name = "Almás pite", categories = emptyList()),
            RecipeSummaryDto(id = secondId, name = "Bableves", categories = listOf(Category.VEGETABLE_STEW)),
        ),
    )
    private val listJson =
        """{"recipes":[{"id":"3f2b8c1e-9a4d-4e6f-8b7a-1c2d3e4f5a6b","name":"Almás pite","categories":[]},""" +
            """{"id":"9c1d2e3f-4a5b-4c6d-8e7f-0a1b2c3d4e5f","name":"Bableves","categories":["VEGETABLE_STEW"]}]}"""

    private fun writeRequest(value: RecipeRequestDto) = ContractJson.encodeToString(RecipeRequestDto.serializer(), value)
    private fun readRequest(text: String) = ContractJson.decodeFromString(RecipeRequestDto.serializer(), text)

    @Test
    fun requestIsWrittenExactly() {
        assertEquals(requestJson, writeRequest(request))
    }

    @Test
    fun requestIsReadBack() {
        assertEquals(request, readRequest(requestJson))
    }

    @Test
    fun emptyDescriptionAndListsAreWrittenExactly() {
        assertEquals(emptyRequestJson, writeRequest(emptyRequest))
    }

    @Test
    fun emptyDescriptionAndListsAreReadBack() {
        assertEquals(emptyRequest, readRequest(emptyRequestJson))
    }

    @Test
    fun requestWithoutDescriptionFails() {
        assertFailsWith<SerializationException> {
            readRequest("""{"name":"Bableves","ingredients":[],"categories":[]}""")
        }
    }

    @Test
    fun requestWithNullDescriptionFails() {
        assertFailsWith<SerializationException> {
            readRequest("""{"name":"Bableves","description":null,"ingredients":[],"categories":[]}""")
        }
    }

    @Test
    fun ingredientWithUnknownUnitFails() {
        assertFailsWith<SerializationException> {
            readRequest(
                """{"name":"Bableves","description":"","ingredients":""" +
                    """[{"quantity":"1","unit":"gerezd","name":"fokhagyma"}],"categories":[]}""",
            )
        }
    }

    @Test
    fun recipeIsWrittenExactly() {
        assertEquals(recipeJson, ContractJson.encodeToString(RecipeDto.serializer(), recipe))
    }

    @Test
    fun recipeIsReadBack() {
        val read = ContractJson.decodeFromString(RecipeDto.serializer(), recipeJson)
        assertEquals(recipe, read)
        assertEquals(firstId, read.id)
        assertEquals("Gulyásleves", read.name)
        assertEquals("Lassan főzve.", read.description)
        assertEquals(ingredients, read.ingredients)
        assertEquals(listOf(Category.MEAT, Category.POTATO), read.categories)
    }

    @Test
    fun listIsWrittenExactly() {
        assertEquals(listJson, ContractJson.encodeToString(RecipeListDto.serializer(), list))
    }

    @Test
    fun listIsReadBack() {
        val read = ContractJson.decodeFromString(RecipeListDto.serializer(), listJson)
        assertEquals(list, read)
        assertEquals(listOf(firstId, secondId), read.recipes.map { it.id })
        assertEquals(listOf("Almás pite", "Bableves"), read.recipes.map { it.name })
        assertEquals(listOf(emptyList(), listOf(Category.VEGETABLE_STEW)), read.recipes.map { it.categories })
    }

    @Test
    fun emptyListIsWrittenExactly() {
        assertEquals("""{"recipes":[]}""", ContractJson.encodeToString(RecipeListDto.serializer(), RecipeListDto(emptyList())))
    }
}
