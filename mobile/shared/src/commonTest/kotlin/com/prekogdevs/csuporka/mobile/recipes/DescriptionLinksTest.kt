package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class DescriptionLinksTest {

    private fun urls(description: String) = parseDescription(description).links.map { it.url }

    @Test
    fun linkOnItsOwnLine_isLeftOutOfTheText() {
        val parsed = parseDescription("Anya receptje\nstreetkitchen.hu/rantott-hal")

        assertThat(parsed.text).isEqualTo("Anya receptje")
        assertThat(parsed.ranges).isEmpty()
        assertThat(parsed.links).containsExactly(
            DescriptionLink(label = "streetkitchen.hu/rantott-hal", url = "https://streetkitchen.hu/rantott-hal"),
        )
    }

    @Test
    fun linkInsideASentence_staysInTheTextWithItsPlace() {
        val parsed = parseDescription("Első sor\nInnen: https://example.com/lecso, és kész")

        assertThat(parsed.text).isEqualTo("Első sor\nInnen: https://example.com/lecso, és kész")
        val (start, end, link) = parsed.ranges.single()
        assertThat(parsed.text.substring(start, end)).isEqualTo("https://example.com/lecso")
        assertThat(link).isEqualTo(DescriptionLink("example.com/lecso", "https://example.com/lecso"))
        assertThat(parsed.links).containsExactly(link)
    }

    @Test
    fun placesFollowTheText_whenAnEarlierLineIsLeftOut() {
        val parsed = parseDescription("www.example.com\nInnen: example.com/a")

        assertThat(parsed.text).isEqualTo("Innen: example.com/a")
        val (start, end) = parsed.ranges.single()
        assertThat(parsed.text.substring(start, end)).isEqualTo("example.com/a")
    }

    @Test
    fun sameLinkTwice_isOneLink() {
        assertThat(urls("https://example.com/a\nInnen: https://example.com/a"))
            .containsExactly("https://example.com/a")
    }

    @Test
    fun severalLinks_keepTheirOrder() {
        assertThat(urls("Innen: b.hu/2 meg a.hu/1")).containsExactly("https://b.hu/2", "https://a.hu/1")
    }

    @Test
    fun httpAndWww_areLinks() {
        assertThat(urls("http://example.com")).containsExactly("http://example.com")
        assertThat(urls("HTTPS://example.com/A")).containsExactly("https://example.com/A")
        assertThat(urls("www.mindmegette.hu")).containsExactly("https://www.mindmegette.hu")
    }

    @Test
    fun punctuationAroundALink_isNotPartOfIt() {
        assertThat(urls("Innen: https://example.com/lecso.")).containsExactly("https://example.com/lecso")
        assertThat(urls("„https://example.com/lecso”!")).containsExactly("https://example.com/lecso")
        assertThat(urls("(streetkitchen.hu/lecso)")).containsExactly("https://streetkitchen.hu/lecso")
        assertThat(urls("(innen: https://example.com/lecso).")).containsExactly("https://example.com/lecso")
    }

    @Test
    fun closingBracketWithItsOpeningOne_belongsToTheLink() {
        assertThat(urls("https://hu.wikipedia.org/wiki/Lecs%C3%B3_(%C3%A9tel)"))
            .containsExactly("https://hu.wikipedia.org/wiki/Lecs%C3%B3_(%C3%A9tel)")
    }

    @Test
    fun linkInBracketsOnItsOwnLine_isLeftOutWithItsBrackets() {
        assertThat(parseDescription("Finom\n(example.com/a)").text).isEqualTo("Finom")
    }

    @Test
    fun missingSpaceAndBareDomain_areNotLinks() {
        assertThat(urls("Főzd puhára.Majd szűrd le.")).isEmpty()
        assertThat(urls("A mindmegette.hu oldalról")).isEmpty()
        assertThat(urls("1/2 kg liszt és/vagy só")).isEmpty()
    }

    @Test
    fun otherSchemes_areNotLinks() {
        assertThat(urls("javascript:alert(1)")).isEmpty()
        assertThat(urls("tel:123")).isEmpty()
        assertThat(urls("file:///etc/hosts")).isEmpty()
        assertThat(urls("ftp://example.com/a")).isEmpty()
        assertThat(urls("https://")).isEmpty()
    }

    @Test
    fun textWithoutLinks_isUnchanged() {
        val text = "Első sor\n\nMásodik sor"

        assertThat(parseDescription(text)).isEqualTo(ParsedDescription(text, emptyList(), emptyList()))
    }

    @Test
    fun blankLinesAroundALeftOutLine_doNotLeaveAGap() {
        assertThat(parseDescription("Elöl\n\nexample.com/a\n\nHátul").text).isEqualTo("Elöl\n\nHátul")
        assertThat(parseDescription("Elöl\n\nexample.com/a").text).isEqualTo("Elöl")
        assertThat(parseDescription("example.com/a").text).isEqualTo("")
    }
}
