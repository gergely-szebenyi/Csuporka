package com.prekogdevs.csuporka.mobile.profile

import com.prekogdevs.csuporka.mobile.domain.household.InviteCode

/** Tells an invite from any other QR code. */
private const val INVITE_PREFIX = "csuporka://invite/"

/** The text that the QR code of an invite holds. */
internal fun InviteCode.toQrText(): String = INVITE_PREFIX + value

/** The invite code in the text of a QR code; `null` when it is not an invite. */
internal fun inviteCodeOf(qrText: String): InviteCode? =
    qrText.trim()
        .takeIf { it.startsWith(INVITE_PREFIX) }
        ?.removePrefix(INVITE_PREFIX)
        ?.takeIf { it.isNotEmpty() }
        ?.let(::InviteCode)
