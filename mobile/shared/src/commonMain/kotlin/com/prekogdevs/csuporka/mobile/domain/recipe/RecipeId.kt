package com.prekogdevs.csuporka.mobile.domain.recipe

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** The backend-assigned identity of a recipe. */
@JvmInline
value class RecipeId(val value: Uuid)
