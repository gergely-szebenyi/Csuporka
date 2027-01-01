package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class DescriptionLinksTest {

    private fun urls(description: String) = findLinks(description).map { it.link.url }

    @Test
    fun linkOnItsOwnLine_isLeftOutOfTheText() {
        val parsed = takeLinksApart("Anya receptje\nstreetkitchen.hu/rantott-hal")

        assertThat(parsed.text).isEqualTo("Anya receptje")
        assertThat(parsed.links).containsExactly(
            DescriptionLink(label = "streetkitchen.hu/rantott-hal", url = "https://streetkitchen.hu/rantott-hal"),
        )
    }

    @Test
    fun linkInsideASentence_staysInTheText() {
        val parsed = takeLinksApart("Első sor\nInnen: https://example.com/lecso, és kész")

        assertThat(parsed.text).isEqualTo("Első sor\nInnen: https://example.com/lecso, és kész")
        assertThat(parsed.links)
            .containsExactly(DescriptionLink("example.com/lecso", "https://example.com/lecso"))
        assertThat(parsed.links.single().label).isEqualTo("example.com/lecso")
    }

    @Test
    fun everyLinkHasItsPlace_onAnyLine() {
        val description = "Első sor\nInnen: https://example.com/lecso, és kész\n(www.example.com)"

        val places = findLinks(description).map { description.substring(it.start, it.end) to it.link.url }

        assertThat(places).containsExactly(
            "https://example.com/lecso" to "https://example.com/lecso",
            "www.example.com" to "https://www.example.com",
        )
    }

    @Test
    fun sameLinkTwice_hasTwoPlaces_butIsOneLink() {
        val description = "https://example.com/a\nInnen: https://example.com/a"

        assertThat(urls(description)).containsExactly("https://example.com/a", "https://example.com/a")
        assertThat(takeLinksApart(description).links.map { it.url }).containsExactly("https://example.com/a")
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
        assertThat(takeLinksApart("Finom\n(example.com/a)").text).isEqualTo("Finom")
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

        assertThat(takeLinksApart(text)).isEqualTo(DescriptionApart(text, emptyList()))
    }

    @Test
    fun wordsWithoutALetterOrDigit_areNotLinks() {
        assertThat(urls("Só – bors & ... !?")).isEmpty()
    }

    @Test
    fun severalBlankLinesOfTheUser_stay() {
        assertThat(takeLinksApart("Elöl\n\n\nHátul").text).isEqualTo("Elöl\n\n\nHátul")
        assertThat(takeLinksApart("Elöl\nexample.com/a\n\nHátul").text).isEqualTo("Elöl\n\nHátul")
        assertThat(takeLinksApart("example.com/a\n\nHátul").text).isEqualTo("Hátul")
    }

    @Test
    fun blankLinesAroundALeftOutLine_doNotLeaveAGap() {
        assertThat(takeLinksApart("Elöl\n\nexample.com/a\n\nHátul").text).isEqualTo("Elöl\n\nHátul")
        assertThat(takeLinksApart("Elöl\n\nexample.com/a").text).isEqualTo("Elöl")
        assertThat(takeLinksApart("example.com/a").text).isEqualTo("")
    }
}
