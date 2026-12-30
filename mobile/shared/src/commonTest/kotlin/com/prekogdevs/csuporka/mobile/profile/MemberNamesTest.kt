package com.prekogdevs.csuporka.mobile.profile

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class MemberNamesTest {

    @Test
    fun initials_areOfTheFirstAndTheLastWord() {
        assertThat(initials("Teszt Elek")).isEqualTo("TE")
        assertThat(initials(" kis  éva mária ")).isEqualTo("KM")
        assertThat(initials("Ágnes")).isEqualTo("Á")
    }

    @Test
    fun withoutAName_theAddressGivesTheInitial() {
        assertThat(initials(null, "teszt@example.com")).isEqualTo("T")
        assertThat(initials(" ", null)).isEqualTo("?")
    }

    @Test
    fun shortName_isTheLastWord() {
        assertThat(shortName("Teszt Elek ")).isEqualTo("Elek")
        assertThat(shortName(null)).isNull()
    }
}
