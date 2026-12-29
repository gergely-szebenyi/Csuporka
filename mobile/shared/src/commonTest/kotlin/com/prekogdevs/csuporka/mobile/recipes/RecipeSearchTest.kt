package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class RecipeSearchTest {

    private val recipes = summaries("Paprikás csirke nokedlivel", "Töltött paprika", "Őszibarackos süti")

    private fun find(query: String) = searchRecipes(recipes, query).map { it.name }

    @Test
    fun withoutAccents_findsTheAccentedName() {
        assertThat(find("toltott")).containsExactly("Töltött paprika")
        assertThat(find("oszibarackos suti")).containsExactly("Őszibarackos süti")
    }

    @Test
    fun withAccents_findsTheSame() {
        assertThat(find("töltött")).containsExactly("Töltött paprika")
    }

    @Test
    fun everyHungarianVowel_isFoundWithoutItsAccent() {
        val all = summaries("áéíóöőúüű ÁÉÍÓÖŐÚÜŰ")

        assertThat(searchRecipes(all, "aeiooouuu aeiooouuu")).isEqualTo(all)
    }

    @Test
    fun accentsStoredAsSeparateCharacters_countAsAccents() {
        assertThat(find("to\u0308lto\u0308tt")).containsExactly("Töltött paprika")
    }

    @Test
    fun caseAndSpacesAtTheEnds_makeNoDifference() {
        assertThat(find("  PAPRIKA ")).containsExactly("Paprikás csirke nokedlivel", "Töltött paprika")
    }

    @Test
    fun emptyOrBlankQuery_findsEveryRecipeInOrder() {
        assertThat(searchRecipes(recipes, "")).isEqualTo(recipes)
        assertThat(searchRecipes(recipes, "   ")).isEqualTo(recipes)
    }

    @Test
    fun textInNoName_findsNothing() {
        assertThat(find("pizza")).isEmpty()
    }
}
