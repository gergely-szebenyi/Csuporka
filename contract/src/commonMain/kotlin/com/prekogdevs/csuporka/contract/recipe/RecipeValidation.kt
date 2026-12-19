package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.error.FieldErrorCode
import com.prekogdevs.csuporka.contract.error.FieldErrorDto
import com.prekogdevs.csuporka.contract.error.fieldError

/**
 * Checks a recipe create or update against [RecipeLimits], as
 * `openspec/specs/contract/contract-validation/spec.md` defines. The backend and the app both call
 * it, and the backend answers 400 `VALIDATION_FAILED` with exactly these field errors.
 *
 * At most one error per field, `REQUIRED` before the length. A blank description is valid. A
 * repeated category is reported at every copy after the first.
 *
 * @return the field errors in the order of the request's properties, list items by index, a
 *   field's own error before its items'; empty when the request is valid.
 */
public fun validateRecipe(request: RecipeRequestDto): List<FieldErrorDto> = buildList {
    checkText("name", request.name, RecipeLimits.NAME_MAX_LENGTH)
    if (request.description.length > RecipeLimits.DESCRIPTION_MAX_LENGTH) {
        add(fieldError("description", FieldErrorCode.TOO_LONG, RecipeLimits.DESCRIPTION_MAX_LENGTH))
    }
    if (request.ingredients.size > RecipeLimits.INGREDIENTS_MAX_COUNT) {
        add(fieldError("ingredients", FieldErrorCode.TOO_MANY, RecipeLimits.INGREDIENTS_MAX_COUNT))
    }
    request.ingredients.forEachIndexed { i, line ->
        checkText("ingredients[$i].quantity", line.quantity, RecipeLimits.QUANTITY_MAX_LENGTH)
        checkText("ingredients[$i].name", line.name, RecipeLimits.INGREDIENT_NAME_MAX_LENGTH)
    }
    val seen = mutableSetOf<Category>()
    request.categories.forEachIndexed { i, category ->
        if (!seen.add(category)) add(fieldError("categories[$i]", FieldErrorCode.DUPLICATE))
    }
}

/** A required text: blank is `REQUIRED`, longer than [maxLength] is `TOO_LONG`. */
private fun MutableList<FieldErrorDto>.checkText(field: String, value: String, maxLength: Int) {
    when {
        value.isBlank() -> add(fieldError(field, FieldErrorCode.REQUIRED))
        value.length > maxLength -> add(fieldError(field, FieldErrorCode.TOO_LONG, maxLength))
    }
}
