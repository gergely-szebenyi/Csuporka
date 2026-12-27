package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

/**
 * Fills every Material 3 color slot from the tokens, so that Material components need no extra
 * arguments to look right (D7). A slot that Figma has no color for gets the nearest token.
 */
internal fun CsuporkaColors.toMaterialColorScheme(darkTheme: Boolean): ColorScheme {
    val scheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    return scheme.copy(
        primary = btn,
        onPrimary = onBtn,
        primaryContainer = honeyBg,
        onPrimaryContainer = honeyText,
        inversePrimary = toastAction,
        secondary = honey,
        onSecondary = onHoney,
        secondaryContainer = honeyBg,
        onSecondaryContainer = ink,
        tertiary = sage,
        onTertiary = onBtn,
        tertiaryContainer = sageBg,
        onTertiaryContainer = sage,
        background = bg,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surface2,
        onSurfaceVariant = muted,
        surfaceTint = surface,
        inverseSurface = toast,
        inverseOnSurface = onToast,
        error = rust,
        onError = onDanger,
        errorContainer = rustBg,
        onErrorContainer = rust,
        outline = line,
        outlineVariant = line2,
        scrim = scrim,
        surfaceBright = surface,
        surfaceDim = surface2,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface2,
        surfaceContainerHighest = surface2,
        primaryFixed = honeyBg,
        primaryFixedDim = honeyL,
        onPrimaryFixed = onHoney,
        onPrimaryFixedVariant = honeyDark,
        secondaryFixed = honeyBg,
        secondaryFixedDim = honeyL,
        onSecondaryFixed = onHoney,
        onSecondaryFixedVariant = honeyDark,
        tertiaryFixed = sageBg,
        tertiaryFixedDim = sageBg,
        onTertiaryFixed = sage,
        onTertiaryFixedVariant = sage,
    )
}

/** Maps the Material 3 type scale onto the Figma text styles. */
internal fun CsuporkaTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = displayClock,
    displayMedium = displayHero,
    displaySmall = displayTitle,
    headlineLarge = displayTitle,
    headlineMedium = displaySheet,
    headlineSmall = displayDialog,
    titleLarge = displayNote,
    titleMedium = displaySection,
    titleSmall = bodyStrong,
    bodyLarge = bodyRegular,
    bodyMedium = bodySmall,
    bodySmall = bodyCaption,
    labelLarge = displayButton,
    labelMedium = labelDefault,
    labelSmall = labelSmall,
)
