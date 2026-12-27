package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Which of Figma's phone sizes a component uses (D10). */
internal enum class SizeVariant {
    /** The small-phone values: Figma's 360pt frames, the "Small" and "Compact" variants. */
    Small,

    /** The default values: Figma's 393pt frames. */
    Default,
}

private val SmallPhoneBelow = 380.dp

/** [SizeVariant.Small] below 380dp window width, [SizeVariant.Default] from 380dp. */
internal fun sizeVariantFor(windowWidth: Dp): SizeVariant =
    if (windowWidth < SmallPhoneBelow) SizeVariant.Small else SizeVariant.Default
