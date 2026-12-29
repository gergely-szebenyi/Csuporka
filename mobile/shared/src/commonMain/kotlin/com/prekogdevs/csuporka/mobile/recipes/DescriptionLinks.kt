package com.prekogdevs.csuporka.mobile.recipes

/**
 * A web link found in a description.
 *
 * @property label the link as it is shown, without its scheme.
 * @property url the address to open; always `http` or `https`.
 */
internal data class DescriptionLink(val label: String, val url: String)

/** The place of a [link] in a text, from [start] up to but not including [end]. */
internal data class LinkRange(val start: Int, val end: Int, val link: DescriptionLink)

/**
 * A description, ready to be shown.
 *
 * @property text the description without the lines that hold only a link; `""` when nothing else
 *   is left.
 * @property ranges the links inside [text].
 * @property links every different link of the whole description, in the order they appear.
 */
internal data class ParsedDescription(
    val text: String,
    val ranges: List<LinkRange>,
    val links: List<DescriptionLink>,
)

/**
 * Finds the web links of a [description], as `specs/mobile/app-recipe-collection/spec.md`,
 * requirements "The app recognizes web links only" and "Links in the description open in the
 * browser", define.
 */
internal fun parseDescription(description: String): ParsedDescription {
    val links = LinkedHashSet<DescriptionLink>()
    val kept = mutableListOf<Line>()
    var afterRemovedLine = false
    for (text in description.lines()) {
        val words = Word.findAll(text).toList()
        val ranges = words.mapNotNull { word -> findLink(word.value)?.shiftedBy(word.range.first) }
        ranges.mapTo(links) { it.link }

        val holdsOnlyALink = words.size == 1 && ranges.size == 1 &&
            text.removeRange(ranges.single().start, ranges.single().end).none { it.isLetterOrDigit() }
        // The blank lines around a removed line would leave a gap in the text.
        val doublesABlankLine = afterRemovedLine && text.isBlank() && kept.lastOrNull()?.text?.isBlank() != false
        when {
            holdsOnlyALink -> afterRemovedLine = true
            !doublesABlankLine -> {
                kept += Line(text, ranges)
                afterRemovedLine = false
            }
        }
    }

    val lines = kept.dropWhile { it.text.isBlank() }.dropLastWhile { it.text.isBlank() }
    val shownRanges = mutableListOf<LinkRange>()
    val shownText = buildString {
        lines.forEachIndexed { index, line ->
            if (index > 0) append('\n')
            line.ranges.mapTo(shownRanges) { it.shiftedBy(length) }
            append(line.text)
        }
    }
    return ParsedDescription(shownText, shownRanges, links.toList())
}

private class Line(val text: String, val ranges: List<LinkRange>)

private fun LinkRange.shiftedBy(offset: Int) = copy(start = start + offset, end = end + offset)

private val Word = Regex("""\S+""")
private val Scheme = Regex("""https?://""", RegexOption.IGNORE_CASE)
private val LinkWithScheme = Regex("""https?://[^/?#]+.*""", RegexOption.IGNORE_CASE)

/** `www.` and a domain name, or any domain name with a path. */
private val LinkWithoutScheme = Regex(
    """www\.([a-z0-9-]+\.)+[a-z]{2,}([:/?#].*)?|([a-z0-9-]+\.)+[a-z]{2,}(:[0-9]+)?/.*""",
    RegexOption.IGNORE_CASE,
)

/** Punctuation that ends a sentence or a quotation rather than a link. */
private const val TRAILING_PUNCTUATION = ".,;:!?…'\"”’»>]}*"

/** The link in one [word], without the punctuation around it. */
private fun findLink(word: String): LinkRange? {
    val scheme = Scheme.find(word)
    val start = scheme?.range?.first ?: word.indexOfFirst { it.isLetterOrDigit() }
    if (start < 0) return null
    var end = word.length
    while (end > start && word.endsWithPunctuation(start, end)) end--
    val address = word.substring(start, end)
    if (scheme == null) {
        if (!LinkWithoutScheme.matches(address)) return null
        return LinkRange(start, end, DescriptionLink(label = address, url = "https://$address"))
    }
    if (!LinkWithScheme.matches(address)) return null
    val label = address.substring(scheme.value.length)
    // Android finds no browser for a scheme in capitals.
    return LinkRange(start, end, DescriptionLink(label = label, url = scheme.value.lowercase() + label))
}

/** A closing bracket belongs to the link only when the link has its opening one. */
private fun String.endsWithPunctuation(start: Int, end: Int): Boolean {
    val last = this[end - 1]
    if (last != ')') return last in TRAILING_PUNCTUATION
    val address = substring(start, end)
    return address.count { it == ')' } > address.count { it == '(' }
}
