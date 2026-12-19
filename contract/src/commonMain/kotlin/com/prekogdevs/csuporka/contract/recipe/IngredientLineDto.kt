package com.prekogdevs.csuporka.contract.recipe

import kotlinx.serialization.Serializable

/**
 * One ingredient line of a recipe, as `openspec/specs/contract/domain-recipe/spec.md`, requirement
 * "Ingredient lines", defines. Its limits are in [RecipeLimits].
 *
 * @property quantity the amount as the person wrote it, such as `1/2` or `1-2`.
 * @property unit the unit from the fixed list.
 * @property name the ingredient's name.
 */
@Serializable
public data class IngredientLineDto(
    val quantity: String,
    val unit: MeasurementUnit,
    val name: String,
)
