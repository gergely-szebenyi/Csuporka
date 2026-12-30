package com.prekogdevs.csuporka.mobile.profile

/** The letters in an avatar: of the first and the last word of [name], else of [email], else "?". */
internal fun initials(name: String?, email: String? = null): String {
    val words = words(name)
    val letters = when (words.size) {
        0 -> email?.trim()?.take(1).orEmpty()
        1 -> words.first().take(1)
        else -> words.first().take(1) + words.last().take(1)
    }
    return letters.uppercase().ifEmpty { "?" }
}

/** The last word of [name], which is the first name in Hungarian order; `null` without a name. */
internal fun shortName(name: String?): String? = words(name).lastOrNull()

private fun words(name: String?): List<String> = name.orEmpty().split(' ').filter { it.isNotEmpty() }
