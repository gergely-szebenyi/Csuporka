package com.prekogdevs.csuporka.mobile.domain

/**
 * Orders names by the Hungarian alphabet, because common Kotlin has no collator: "cs" stands after
 * every "c", and "ö" after every "o". A long vowel counts as its short pair, and decides only
 * between names that are otherwise the same. Case does not count.
 */
val HungarianOrder: Comparator<String> = Comparator { a, b ->
    compareLetters(lettersOf(a), lettersOf(b)).takeIf { it != 0 }
        ?: a.lowercase().compareTo(b.lowercase()).takeIf { it != 0 }
        ?: a.compareTo(b)
}

private val Alphabet = listOf(
    "a", "b", "c", "cs", "d", "dz", "dzs", "e", "f", "g", "gy", "h", "i", "j", "k", "l", "ly", "m", "n", "ny", "o",
    "ö", "p", "q", "r", "s", "sz", "t", "ty", "u", "ü", "v", "w", "x", "y", "z", "zs",
)

private val ShortVowels = mapOf('á' to 'a', 'é' to 'e', 'í' to 'i', 'ó' to 'o', 'ő' to 'ö', 'ú' to 'u', 'ű' to 'ü')

/** How a letter begins, with the letters it stands for: "ssz" is a long "sz". The longest are first. */
private val Spellings: List<Pair<String, List<Int>>> = Alphabet.flatMapIndexed { index, letter ->
    val short = letter to listOf(index)
    if (letter.length == 1) listOf(short) else listOf(short, letter.first() + letter to listOf(index, index))
}.sortedByDescending { it.first.length }

/** The places of the letters of [name] in the alphabet. Other characters stand before every letter. */
private fun lettersOf(name: String): List<Int> {
    val text = name.lowercase().map { ShortVowels[it] ?: it }.joinToString("")
    return buildList {
        var at = 0
        while (at < text.length) {
            val spelling = Spellings.firstOrNull { text.startsWith(it.first, startIndex = at) }
            if (spelling == null) add(text[at].code - Char.MAX_VALUE.code - 1) else addAll(spelling.second)
            at += spelling?.first?.length ?: 1
        }
    }
}

private fun compareLetters(a: List<Int>, b: List<Int>): Int =
    a.zip(b).firstOrNull { (x, y) -> x != y }?.let { (x, y) -> x.compareTo(y) } ?: a.size.compareTo(b.size)
