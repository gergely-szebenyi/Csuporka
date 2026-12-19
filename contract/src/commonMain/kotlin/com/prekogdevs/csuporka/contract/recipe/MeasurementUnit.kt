package com.prekogdevs.csuporka.contract.recipe

import kotlinx.serialization.Serializable

/**
 * The fixed list of ingredient units, defined in `openspec/specs/contract/domain-recipe/spec.md`,
 * requirement "Ingredient lines". The constant's name is its key on the wire. The apps show their
 * own label for each, given here in brackets.
 */
@Serializable
public enum class MeasurementUnit {
    /** g */
    GRAM,

    /** dkg */
    DECAGRAM,

    /** kg */
    KILOGRAM,

    /** ml */
    MILLILITER,

    /** dl */
    DECILITER,

    /** l */
    LITER,

    /** db */
    PIECE,

    /** ek */
    TABLESPOON,

    /** tk */
    TEASPOON,

    /** kk */
    COFFEE_SPOON,

    /** csipet */
    PINCH,
}
