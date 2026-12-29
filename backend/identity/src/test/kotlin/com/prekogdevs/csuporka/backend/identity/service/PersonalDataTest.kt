package com.prekogdevs.csuporka.backend.identity.service

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

class PersonalDataTest {

    @Test
    fun `an ordinary name stays as it is`() {
        assertThat(cleanName("Őri-Kovács Űrhajós Béla 🍲")).isEqualTo("Őri-Kovács Űrhajós Béla 🍲")
        assertThat(cleanName("a".repeat(100))).isEqualTo("a".repeat(100))
    }

    @Test
    fun `a long name is cut to 100 characters`() {
        assertThat(cleanName("a".repeat(150))).isEqualTo("a".repeat(100))
        assertThat(cleanName("a".repeat(99) + " b")).isEqualTo("a".repeat(99))
    }

    @Test
    fun `an emoji is never cut in half`() {
        assertThat(cleanName("a".repeat(99) + "🍲")).isEqualTo("a".repeat(99))
        assertThat(cleanName("a".repeat(98) + "🍲")).isEqualTo("a".repeat(98) + "🍲")
    }

    @Test
    fun `control characters and spaces at the ends are removed`() {
        assertThat(cleanName(" Teszt\u0000 Elek\n")).isEqualTo("Teszt Elek")
        assertThat(cleanEmail(" teszt.elek@example.com\u0000 ")).isEqualTo("teszt.elek@example.com")
    }

    @Test
    fun `half a character pair is replaced`() {
        assertThat(cleanName("Elek\uD83C")).isEqualTo("Elek?")
    }

    @Test
    fun `a value with nothing left is missing`() {
        listOf("", "   ", "\u0000", " \n\t ").forEach {
            assertThat(cleanName(it)).isNull()
            assertThat(cleanEmail(it)).isNull()
        }
    }

    @Test
    fun `an email address has no limit`() {
        val long = "a".repeat(300) + "@example.com"
        assertThat(cleanEmail(long)).isEqualTo(long)
    }
}
