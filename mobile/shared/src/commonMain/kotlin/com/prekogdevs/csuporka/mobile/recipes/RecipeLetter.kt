package com.prekogdevs.csuporka.mobile.recipes

/** The Hungarian letters written with several characters, the longest first. */
private val MultiCharacterLetters = listOf("Dzs", "Cs", "Dz", "Gy", "Ly", "Ny", "Sz", "Ty", "Zs")

/** Stands for every name that does not start with a letter. */
private const val NO_LETTER = "#"

/**
 * The Hungarian letter that a recipe called [name] stands under. A long vowel belongs to its short
 * pair, as in the backend's order, so a letter never comes back later in the list.
 */
internal fun recipeLetter(name: String): String {
    val start = name.trimStart()
    MultiCharacterLetters.firstOrNull { start.startsWith(it, ignoreCase = true) }?.let { return it }
    val first = start.firstOrNull()?.takeIf { it.isLetter() } ?: return NO_LETTER
    return when (val letter = first.uppercaseChar()) {
        'Á' -> "A"
        'É' -> "E"
        'Í' -> "I"
        'Ó' -> "O"
        'Ő' -> "Ö"
        'Ú' -> "U"
        'Ű' -> "Ü"
        else -> letter.toString()
    }
}
