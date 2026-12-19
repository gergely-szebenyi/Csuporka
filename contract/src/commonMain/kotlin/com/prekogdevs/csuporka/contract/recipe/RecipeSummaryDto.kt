package com.prekogdevs.csuporka.contract.recipe

import com.prekogdevs.csuporka.contract.json.UuidSerializer
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

/**
 * One recipe in the recipe collection. The whole recipe is read from [RecipePaths.RECIPE].
 *
 * @property id the recipe's UUID.
 * @property name the recipe's name.
 * @property categories the recipe's categories.
 */
@Serializable
public data class RecipeSummaryDto(
    @Serializable(with = UuidSerializer::class) val id: Uuid,
    val name: String,
    val categories: List<Category>,
)
