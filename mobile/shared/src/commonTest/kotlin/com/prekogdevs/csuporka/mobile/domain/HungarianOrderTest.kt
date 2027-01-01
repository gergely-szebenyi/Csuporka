package com.prekogdevs.csuporka.mobile.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import kotlin.test.Test

class HungarianOrderTest {

    private fun assertOrder(vararg names: String) {
        assertThat(names.reversed().sortedWith(HungarianOrder)).containsExactly(*names)
    }

    @Test
    fun longVowel_countsAsItsShortPair() = assertOrder("Ecet", "Édeskömény", "Eper", "Tejföl", "Tészta", "Tojás")

    @Test
    fun longVowel_isSecond_whenNothingElseDiffers() = assertOrder("kor", "kór", "korpa")

    @Test
    fun oAndUWithDots_areLettersOfTheirOwn() = assertOrder("Olaj", "Ózon", "Öntet", "Őszibarack", "Uborka", "Üdítő")

    @Test
    fun lettersOfSeveralCharacters_standAfterTheirFirstCharacter() {
        assertOrder("Cukor", "Curry", "Csirke", "Dió")
        assertOrder("Só", "Sütőtök", "Szalonna", "Tej")
        assertOrder("Dió", "Dzadziki", "Dzsem", "Eper")
    }

    @Test
    fun longLetterOfSeveralCharacters_isItsShortPairTwice() = assertOrder("masni", "maszat", "massza", "mata")

    @Test
    fun caseDoesNotCount_andOtherCharactersComeFirst() =
        assertOrder("7 fűszer", "alma", "Alma szósz", "Almaecet", "banán")

    @Test
    fun evenTheLastCharacter_comesBeforeTheLetters() = assertOrder("\uFFFF", "alma")
}
