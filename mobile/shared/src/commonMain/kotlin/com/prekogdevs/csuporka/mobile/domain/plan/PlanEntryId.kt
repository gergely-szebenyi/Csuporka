package com.prekogdevs.csuporka.mobile.domain.plan

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The backend-assigned identity of a plan entry. */
@JvmInline
value class PlanEntryId(val value: Uuid)
