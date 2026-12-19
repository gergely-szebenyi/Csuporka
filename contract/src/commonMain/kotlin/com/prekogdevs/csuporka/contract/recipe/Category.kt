package com.prekogdevs.csuporka.contract.recipe

import kotlinx.serialization.Serializable

/**
 * The fixed set of recipe categories, defined in `openspec/specs/contract/domain-recipe/spec.md`,
 * requirement "Categories are a fixed set". The constant's name is its key on the wire. The apps
 * show their own label for each.
 */
@Serializable
public enum class Category {
    /** Főzelék. */
    VEGETABLE_STEW,
    MEAT,
    FISH,
    RICE,
    POTATO,
    PASTA,
}
