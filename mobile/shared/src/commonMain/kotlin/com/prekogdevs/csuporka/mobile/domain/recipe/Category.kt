package com.prekogdevs.csuporka.mobile.domain.recipe

/**
 * The fixed set of recipe categories: the contract's `Category`
 * (`com.prekogdevs.csuporka.contract.recipe.Category`), with the same constants in the same order.
 * The two change together; the mapping in `RecipeMapping.kt` stops compiling when they differ.
 *
 * The declaration order is the order the app shows the categories in: Főzelék, Hús, Hal, Rizs,
 * Krumpli, Tészta. `categories.sorted()` gives it. Each constant's Hungarian label is
 * [Category.label].
 */
enum class Category {
    VEGETABLE_STEW,
    MEAT,
    FISH,
    RICE,
    POTATO,
    PASTA,
}
