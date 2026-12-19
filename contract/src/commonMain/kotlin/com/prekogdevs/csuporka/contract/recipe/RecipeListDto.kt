package com.prekogdevs.csuporka.contract.recipe

import kotlinx.serialization.Serializable

/**
 * The household's recipe collection, whole, in the order
 * `openspec/specs/contract/domain-recipe/spec.md`, requirement "The recipe collection is ordered
 * by name", defines.
 *
 * @property recipes every recipe of the household; empty when there is none.
 */
@Serializable
public data class RecipeListDto(
    val recipes: List<RecipeSummaryDto>,
)
