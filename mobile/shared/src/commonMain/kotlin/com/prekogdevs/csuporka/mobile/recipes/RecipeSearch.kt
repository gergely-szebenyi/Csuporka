package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary

/**
 * The [recipes] whose name contains [query], in their order. Upper and lower case, accents, and
 * spaces at either end of the query make no difference. An empty query finds every recipe.
 */
internal fun searchRecipes(recipes: List<RecipeSummary>, query: String): List<RecipeSummary> {
    val wanted = query.trim().withoutCaseAndAccents()
    if (wanted.isEmpty()) return recipes
    return recipes.filter { wanted in it.name.withoutCaseAndAccents() }
}

internal fun String.withoutCaseAndAccents(): String = buildString {
    for (char in this@withoutCaseAndAccents.lowercase()) {
        when (char) {
            'á' -> append('a')
            'é' -> append('e')
            'í' -> append('i')
            'ó', 'ö', 'ő' -> append('o')
            'ú', 'ü', 'ű' -> append('u')
            // An accent stored as a character of its own, as in text pasted from a Mac.
            else -> if (char.category != CharCategory.NON_SPACING_MARK) append(char)
        }
    }
}
