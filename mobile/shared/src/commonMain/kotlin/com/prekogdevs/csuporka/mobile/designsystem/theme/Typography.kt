package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * The Figma text styles, except Display/Wordmark and Display/Wordmark XL: the app draws the
 * wordmark as an image (D9, D29). `displayHero` is Display/Hero, `labelChipLink` is Label/Chip Link.
 * Sizes are in `sp`, so every style follows the system text size (D11).
 */
@Immutable
internal data class CsuporkaTypography(
    val displayClock: TextStyle,
    val displayHero: TextStyle,
    val displayHeroCompact: TextStyle,
    val displayTitle: TextStyle,
    val displayTitleCompact: TextStyle,
    val displaySheet: TextStyle,
    val displayDialog: TextStyle,
    val displayNote: TextStyle,
    val displaySection: TextStyle,
    val displayButton: TextStyle,
    val displayButtonSmall: TextStyle,
    val bodyStrong: TextStyle,
    val bodyStrongSmall: TextStyle,
    val bodyItem: TextStyle,
    val bodyRegular: TextStyle,
    val bodySmall: TextStyle,
    val bodyCaption: TextStyle,
    val labelChip: TextStyle,
    val labelChipLink: TextStyle,
    val labelDefault: TextStyle,
    val labelSmall: TextStyle,
    val labelMicro: TextStyle,
    val handLarge: TextStyle,
    val handDefault: TextStyle,
    val handSmall: TextStyle,
)

/**
 * Figma's line height is applied with the text centered in it and nothing trimmed, because
 * Baloo 2's own line height (1.6 times its size) is much taller than Figma's.
 */
private val FigmaLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = 0.em,
    decoration: TextDecoration? = null,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    textDecoration = decoration,
    lineHeightStyle = FigmaLineHeightStyle,
)

internal fun csuporkaTypography(fonts: CsuporkaFontFamilies): CsuporkaTypography {
    val display = fonts.display
    val body = fonts.body
    val hand = fonts.hand
    val semiBold = FontWeight.SemiBold
    val bold = FontWeight.Bold
    val extraBold = FontWeight.ExtraBold
    return CsuporkaTypography(
        displayClock = style(display, semiBold, 86.sp, 86.sp, (-0.02).em),
        displayHero = style(display, semiBold, 32.sp, 34.sp, (-0.01).em),
        displayHeroCompact = style(display, semiBold, 29.sp, 30.sp, (-0.01).em),
        displayTitle = style(display, semiBold, 27.sp, 30.sp),
        displayTitleCompact = style(display, semiBold, 25.sp, 28.sp),
        displaySheet = style(display, semiBold, 24.sp, 28.sp),
        displayDialog = style(display, semiBold, 22.sp, 25.sp),
        displayNote = style(display, semiBold, 21.sp, 24.sp),
        displaySection = style(display, semiBold, 17.sp, 20.sp),
        displayButton = style(display, semiBold, 16.sp, 20.sp),
        displayButtonSmall = style(display, semiBold, 14.5.sp, 18.sp),
        bodyStrong = style(body, extraBold, 15.5.sp, 19.sp),
        bodyStrongSmall = style(body, extraBold, 15.sp, 19.sp),
        bodyItem = style(body, bold, 14.5.sp, 20.sp),
        bodyRegular = style(body, semiBold, 14.5.sp, 21.sp),
        bodySmall = style(body, semiBold, 13.5.sp, 19.sp),
        bodyCaption = style(body, semiBold, 12.5.sp, 17.sp),
        labelChip = style(body, extraBold, 13.5.sp, 17.sp),
        labelChipLink = style(body, extraBold, 13.5.sp, 17.sp, decoration = TextDecoration.Underline),
        labelDefault = style(body, extraBold, 13.sp, 17.sp),
        labelSmall = style(body, extraBold, 12.5.sp, 16.sp),
        labelMicro = style(body, extraBold, 11.sp, 13.sp),
        handLarge = style(hand, bold, 23.sp, 23.sp),
        handDefault = style(hand, bold, 21.sp, 21.sp),
        handSmall = style(hand, bold, 19.sp, 19.sp),
    )
}
