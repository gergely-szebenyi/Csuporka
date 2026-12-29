package com.prekogdevs.csuporka.mobile.domain.recipe

import com.prekogdevs.csuporka.contract.recipe.RecipeLimits
import com.prekogdevs.csuporka.contract.recipe.validateRecipe
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.result.toDomain

/**
 * Checks the draft with the contract's recipe validator, as
 * `openspec/specs/contract/contract-validation/spec.md`, requirement "Both sides check requests with
 * the contract's validators", requires.
 *
 * @return success, or [DataError.Validation] with the same field errors, in the same order, that
 *   the backend's 400 `VALIDATION_FAILED` response gives for this recipe.
 */
fun RecipeDraft.validate(): EmptyResult<DataError.Validation> {
    val errors = validateRecipe(toRequestDto()).map { it.toDomain() }
    return if (errors.isEmpty()) Result.Success(Unit) else Result.Error(DataError.Validation(errors))
}

/** The most ingredient lines a recipe can have; [validate] refuses more. */
const val MAX_INGREDIENT_LINES: Int = RecipeLimits.INGREDIENTS_MAX_COUNT
