package com.prekogdevs.csuporka.contract.recipe

/**
 * The recipe's field limits, from `openspec/specs/contract/domain-recipe/spec.md`, requirements
 * "Recipe fields" and "Ingredient lines". Every minimum is 1 character and is checked as
 * `REQUIRED`, so there are no minimum constants. Lengths are counted with `String.length`.
 */
public object RecipeLimits {
    public const val NAME_MAX_LENGTH: Int = 100
    public const val DESCRIPTION_MAX_LENGTH: Int = 5000
    public const val INGREDIENTS_MAX_COUNT: Int = 50
    public const val QUANTITY_MAX_LENGTH: Int = 20
    public const val INGREDIENT_NAME_MAX_LENGTH: Int = 100
}
