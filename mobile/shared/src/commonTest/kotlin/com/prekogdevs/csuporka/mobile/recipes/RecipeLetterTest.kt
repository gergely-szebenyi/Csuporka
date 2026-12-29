package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class RecipeLetterTest {

    @Test
    fun longVowel_standsUnderItsShortPair() {
        assertThat(recipeLetter("Áfonyás muffin")).isEqualTo("A")
        assertThat(recipeLetter("Almás pite")).isEqualTo("A")
        assertThat(listOf("Étel", "Ír", "Óriás", "Őszi", "Úri", "Űr").map(::recipeLetter))
            .isEqualTo(listOf("E", "I", "O", "Ö", "U", "Ü"))
    }

    @Test
    fun doubleLetters_areLettersOfTheirOwn() {
        val names = listOf(
            "Cukkinis tészta", "Csirkepaprikás", "Dinnye", "Dzadziki", "Dzsem", "Gulyás", "Gyümölcsleves",
            "Lyoni", "Nyúl", "Szilva", "Tyúkhúsleves", "Zsemle",
        )

        assertThat(names.map(::recipeLetter))
            .isEqualTo(listOf("C", "Cs", "D", "Dz", "Dzs", "G", "Gy", "Ly", "Ny", "Sz", "Ty", "Zs"))
    }

    @Test
    fun case_makesNoDifference() {
        assertThat(recipeLetter("csirke")).isEqualTo("Cs")
        assertThat(recipeLetter("CSIRKE")).isEqualTo("Cs")
        assertThat(recipeLetter("bableves")).isEqualTo("B")
    }

    @Test
    fun nameWithoutALetterAtTheStart_standsUnderTheHash() {
        assertThat(recipeLetter("3 perces tészta")).isEqualTo("#")
        assertThat(recipeLetter("„Finom” leves")).isEqualTo("#")
        assertThat(recipeLetter("")).isEqualTo("#")
    }
}
