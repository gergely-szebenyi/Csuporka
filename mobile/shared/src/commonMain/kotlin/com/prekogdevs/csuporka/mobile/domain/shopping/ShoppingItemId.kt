package com.prekogdevs.csuporka.mobile.domain.shopping

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The backend-assigned identity of a shopping list item. */
@JvmInline
value class ShoppingItemId(val value: Uuid)
