package com.prekogdevs.csuporka.mobile.domain.recipe

/**
 * The fixed list of ingredient units: the contract's `MeasurementUnit`
 * (`com.prekogdevs.csuporka.contract.recipe.MeasurementUnit`), with the same constants in the same
 * order. The two change together; the mapping in `RecipeMapping.kt` stops compiling when they
 * differ. Each constant's Hungarian label is [MeasurementUnit.label].
 */
enum class MeasurementUnit {
    GRAM,
    DECAGRAM,
    KILOGRAM,
    MILLILITER,
    DECILITER,
    LITER,
    PIECE,
    TABLESPOON,
    TEASPOON,
    COFFEE_SPOON,
    PINCH,
}
