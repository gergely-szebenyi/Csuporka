package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Figma `radius/…` variables of the "Layout" collection. */
@Immutable
internal data class CsuporkaRadius(
    /** radius/xs */ val xs: Dp = 3.dp,
    /** radius/sm */ val sm: Dp = 10.dp,
    /** radius/md */ val md: Dp = 12.dp,
    /** radius/md-alt */ val mdAlt: Dp = 13.dp,
    /** radius/lg */ val lg: Dp = 14.dp,
    /** radius/lg-alt */ val lgAlt: Dp = 15.dp,
    /** radius/xl */ val xl: Dp = 22.dp,
    /** radius/2xl; a Kotlin name cannot start with a digit. */ val xl2: Dp = 26.dp,
    /** radius/sheet */ val sheet: Dp = 28.dp,
    /** radius/full */ val full: Dp = 999.dp,
)
