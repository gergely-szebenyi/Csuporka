package com.prekogdevs.csuporka.mobile.domain.household

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The backend-assigned identity of a household. */
@JvmInline
value class HouseholdId(val value: Uuid)
