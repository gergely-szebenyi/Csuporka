package com.prekogdevs.csuporka.backend.identity.service

private const val MAX_NAME_LENGTH = 100

/** A name as it is stored: storable characters only, at most 100 long; `null` when nothing is left. */
internal fun cleanName(name: String): String? = storableText(name)?.let {
    val cut = it.take(MAX_NAME_LENGTH)
    // A character pair, such as an emoji, that the cut has halved goes entirely.
    (if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut).trimEnd()
}

/** An email address as it is stored: storable characters only; `null` when nothing is left. */
internal fun cleanEmail(email: String): String? = storableText(email)

private fun storableText(text: String): String? =
    // PostgreSQL cannot store U+0000 or half a character pair; the encoding turns the latter into "?".
    text.filterNot(Char::isISOControl).encodeToByteArray().decodeToString().trim().ifEmpty { null }
