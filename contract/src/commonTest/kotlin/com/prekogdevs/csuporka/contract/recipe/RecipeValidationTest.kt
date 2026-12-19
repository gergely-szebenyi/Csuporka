package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.error.FieldErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import kotlin.test.Test
import kotlin.test.assertEquals

class RecipeValidationTest {
    private val emoji = "🍲" // 🍲, two UTF-16 code units

    private fun line(quantity: String = "1", name: String = "Só") =
        IngredientLineDto(quantity = quantity, unit = MeasurementUnit.PIECE, name = name)

    private fun recipe(
        name: String = "Bableves",
        description: String = "",
        ingredients: List<IngredientLineDto> = emptyList(),
        categories: List<Category> = emptyList(),
    ) = RecipeRequestDto(name = name, description = description, ingredients = ingredients, categories = categories)

    private fun required(field: String) = FieldErrorDto(field = field, code = FieldErrorCode.REQUIRED, min = null, max = null)
    private fun tooLong(field: String, max: Int) = FieldErrorDto(field = field, code = FieldErrorCode.TOO_LONG, min = null, max = max)
    private fun tooMany(field: String, max: Int) = FieldErrorDto(field = field, code = FieldErrorCode.TOO_MANY, min = null, max = max)
    private fun duplicate(field: String) = FieldErrorDto(field = field, code = FieldErrorCode.DUPLICATE, min = null, max = null)

    private fun assertValid(request: RecipeRequestDto) = assertEquals(emptyList(), validateRecipe(request))

    // "A valid request has no field errors"

    @Test
    fun recipeAtEveryLimitIsValid() {
        assertValid(
            recipe(
                name = "n".repeat(100),
                description = "d".repeat(5000),
                ingredients = List(50) { line(quantity = "q".repeat(20), name = "i".repeat(100)) },
                categories = Category.entries.toList(),
            ),
        )
    }

    @Test
    fun recipeWithOnlyANameIsValid() {
        assertValid(recipe(name = "Bableves", description = "", ingredients = emptyList(), categories = emptyList()))
    }

    // Name

    @Test
    fun emptyNameIsRequired() {
        assertEquals(listOf(required("name")), validateRecipe(recipe(name = "")))
    }

    @Test
    fun nameOfOneCharacterIsValid() {
        assertValid(recipe(name = "a"))
    }

    @Test
    fun nameOf100CharactersIsValid() {
        assertValid(recipe(name = "a".repeat(100)))
    }

    @Test
    fun nameOf101CharactersIsTooLong() {
        assertEquals(listOf(tooLong("name", 100)), validateRecipe(recipe(name = "a".repeat(101))))
    }

    @Test
    fun emojiInTheNameCountsAsTwo() {
        assertEquals(listOf(tooLong("name", 100)), validateRecipe(recipe(name = "a".repeat(99) + emoji)))
        assertValid(recipe(name = "a".repeat(98) + emoji))
    }

    @Test
    fun nameOfOnlyNoBreakSpacesIsRequired() {
        assertEquals(listOf(required("name")), validateRecipe(recipe(name = "  ")))
    }

    @Test
    fun longNameOfOnlySpacesIsRequiredNotTooLong() {
        assertEquals(listOf(required("name")), validateRecipe(recipe(name = " ".repeat(101))))
    }

    // Description

    @Test
    fun descriptionOfOnlySpacesIsValid() {
        assertValid(recipe(description = "   "))
    }

    @Test
    fun descriptionOf5000CharactersIsValid() {
        assertValid(recipe(description = "d".repeat(5000)))
    }

    @Test
    fun descriptionOf5001CharactersIsTooLong() {
        assertEquals(listOf(tooLong("description", 5000)), validateRecipe(recipe(description = "d".repeat(5001))))
    }

    // Ingredient lines

    @Test
    fun fiftyLinesAreValid() {
        assertValid(recipe(ingredients = List(50) { line() }))
    }

    @Test
    fun fiftyOneLinesAreTooMany() {
        assertEquals(listOf(tooMany("ingredients", 50)), validateRecipe(recipe(ingredients = List(51) { line() })))
    }

    @Test
    fun emptyQuantityIsRequired() {
        assertEquals(listOf(required("ingredients[0].quantity")), validateRecipe(recipe(ingredients = listOf(line(quantity = "")))))
    }

    @Test
    fun quantityOfOneCharacterIsValid() {
        assertValid(recipe(ingredients = listOf(line(quantity = "1"))))
    }

    @Test
    fun quantityOf20CharactersIsValid() {
        assertValid(recipe(ingredients = listOf(line(quantity = "q".repeat(20)))))
    }

    @Test
    fun quantityOf21CharactersIsTooLong() {
        assertEquals(
            listOf(tooLong("ingredients[0].quantity", 20)),
            validateRecipe(recipe(ingredients = listOf(line(quantity = "q".repeat(21)), line()))),
        )
    }

    @Test
    fun emptyIngredientNameIsRequired() {
        assertEquals(
            listOf(required("ingredients[1].name")),
            validateRecipe(recipe(ingredients = listOf(line(), line(name = " ")))),
        )
    }

    @Test
    fun ingredientNameOfOneCharacterIsValid() {
        assertValid(recipe(ingredients = listOf(line(name = "a"))))
    }

    @Test
    fun ingredientNameOf100CharactersIsValid() {
        assertValid(recipe(ingredients = listOf(line(name = "i".repeat(100)))))
    }

    @Test
    fun ingredientNameOf101CharactersIsTooLong() {
        assertEquals(
            listOf(tooLong("ingredients[0].name", 100)),
            validateRecipe(recipe(ingredients = listOf(line(name = "i".repeat(101))))),
        )
    }

    @Test
    fun quantityErrorComesBeforeNameErrorOfTheSameLine() {
        assertEquals(
            listOf(required("ingredients[0].quantity"), required("ingredients[0].name")),
            validateRecipe(recipe(ingredients = listOf(line(quantity = "", name = "")))),
        )
    }

    // Categories

    @Test
    fun categoryThreeTimesIsDuplicateAtSecondAndThirdCopy() {
        assertEquals(
            listOf(duplicate("categories[1]"), duplicate("categories[2]")),
            validateRecipe(recipe(categories = listOf(Category.MEAT, Category.MEAT, Category.MEAT))),
        )
    }

    @Test
    fun repeatAfterAnotherCategoryIsDuplicateAtItsIndex() {
        assertEquals(
            listOf(duplicate("categories[2]")),
            validateRecipe(recipe(categories = listOf(Category.FISH, Category.RICE, Category.FISH))),
        )
    }

    // "Field errors come in a fixed order"

    @Test
    fun errorsInSeveralFieldsComeInFieldOrder() {
        val lines = List(51) { i -> if (i == 2) line(name = "") else line() }
        assertEquals(
            listOf(
                required("name"),
                tooMany("ingredients", 50),
                required("ingredients[2].name"),
                duplicate("categories[1]"),
            ),
            validateRecipe(recipe(name = "", ingredients = lines, categories = listOf(Category.FISH, Category.FISH))),
        )
    }

    @Test
    fun sameRequestTwiceGivesEqualResults() {
        val request = recipe(
            name = "",
            description = "d".repeat(5001),
            ingredients = listOf(line(quantity = "q".repeat(21), name = "")),
            categories = listOf(Category.PASTA, Category.PASTA),
        )
        val first = validateRecipe(request)
        assertEquals(5, first.size)
        assertEquals(first, validateRecipe(request))
    }
}
