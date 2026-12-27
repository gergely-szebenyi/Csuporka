package com.prekogdevs.csuporka.mobile.domain.user

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The backend-assigned identity of a user. */
@JvmInline
value class UserId(val value: Uuid)
