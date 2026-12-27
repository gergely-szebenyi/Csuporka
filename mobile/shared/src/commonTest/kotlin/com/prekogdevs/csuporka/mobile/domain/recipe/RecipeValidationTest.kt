package com.prekogdevs.csuporka.mobile.domain.recipe

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.contract.recipe.validateRecipe
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.FieldError
import com.prekogdevs.csuporka.mobile.domain.result.FieldErrorCode
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.Test

class RecipeValidationTest {

    @Test
    fun recipeAtEveryLimit_passes() {
        val draft = RecipeDraft(
            name = "n".repeat(100),
            description = "d".repeat(5000),
            ingredients = List(50) { line(quantity = "1".repeat(20), name = "i".repeat(100)) },
            categories = Category.entries.toSet(),
        )

        assertThat(draft.validate()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun recipeWithOnlyAName_passes() {
        val draft = draft(name = "Bableves")

        assertThat(draft.validate()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun nameOf101Characters_failsWithTooLongAndTheMaximum100() {
        val draft = draft(name = "n".repeat(101))

        assertThat(draft.validate()).isEqualTo(
            failure(FieldError(field = "name", code = FieldErrorCode.TOO_LONG, min = null, max = 100)),
        )
        assertMatchesTheContract(draft)
    }

    @Test
    fun emptyName_failsWithRequired() {
        val draft = draft(name = "")

        assertThat(draft.validate()).isEqualTo(
            failure(FieldError(field = "name", code = FieldErrorCode.REQUIRED, min = null, max = null)),
        )
        assertMatchesTheContract(draft)
    }

    @Test
    fun errorsInSeveralFields_failWithAllThreeInOrder() {
        val draft = draft(
            name = "",
            ingredients = List(51) { i -> line(name = if (i == 2) "" else "lencse") },
        )

        assertThat(draft.validate()).isEqualTo(
            failure(
                FieldError(field = "name", code = FieldErrorCode.REQUIRED, min = null, max = null),
                FieldError(field = "ingredients", code = FieldErrorCode.TOO_MANY, min = null, max = 50),
                FieldError(field = "ingredients[2].name", code = FieldErrorCode.REQUIRED, min = null, max = null),
            ),
        )
        assertMatchesTheContract(draft)
    }

    @Test
    fun categoryChosenTwice_isHeldOnceAndGivesNoDuplicate() {
        val categories = setOf(Category.MEAT, Category.MEAT)
        val draft = draft(name = "Pörkölt", categories = categories)

        assertThat(draft.categories.toList()).containsExactly(Category.MEAT)
        assertThat(draft.validate()).isEqualTo(Result.Success(Unit))
    }

    /** The check gives exactly the contract validator's errors, converted field by field. */
    private fun assertMatchesTheContract(draft: RecipeDraft) {
        val expected = validateRecipe(draft.toRequestDto()).map {
            FieldError(
                field = it.field,
                code = FieldErrorCode.valueOf(it.code.name),
                min = it.min,
                max = it.max,
            )
        }
        assertThat(draft.validate()).isEqualTo(Result.Error(DataError.Validation(expected)))
    }

    private fun failure(vararg errors: FieldError) = Result.Error(DataError.Validation(errors.toList()))

    private fun draft(
        name: String,
        ingredients: List<IngredientLine> = emptyList(),
        categories: Set<Category> = emptySet(),
    ) = RecipeDraft(name = name, description = "", ingredients = ingredients, categories = categories)

    private fun line(quantity: String = "1", name: String = "lencse") =
        IngredientLine(quantity = quantity, unit = MeasurementUnit.PIECE, name = name)
}
