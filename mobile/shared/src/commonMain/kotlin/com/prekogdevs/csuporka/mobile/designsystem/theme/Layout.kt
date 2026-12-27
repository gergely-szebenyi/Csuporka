package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Figma `layout/…` variables of the "Layout" collection. */
@Immutable
internal data class CsuporkaLayout(
    /** layout/screen-edge */ val screenEdge: Dp = 20.dp,
    /** layout/margin-line */ val marginLine: Dp = 64.dp,
    /** layout/content-inset */ val contentInset: Dp = 78.dp,
    /** layout/touch-target */ val touchTarget: Dp = 48.dp,
    /** layout/row-min */ val rowMin: Dp = 56.dp,
    /** layout/icon-button */ val iconButton: Dp = 44.dp,
)
