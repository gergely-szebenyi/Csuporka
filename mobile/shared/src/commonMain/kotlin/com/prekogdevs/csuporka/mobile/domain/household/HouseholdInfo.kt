package com.prekogdevs.csuporka.mobile.domain.household

import kotlin.jvm.JvmInline

/** The user's household with its members, the user among them. */
data class HouseholdInfo(val household: Household, val members: List<HouseholdMember>)

/** @property name `null` when the member's sign-in provider gave none. */
data class HouseholdMember(val name: String?, val isCurrentUser: Boolean = false)

/** What a user sees of a household before joining it. */
data class InvitedHousehold(val name: String, val members: List<HouseholdMember>)

/** The code that lets a user join a household. It does not expire. */
@JvmInline
value class InviteCode(val value: String)
