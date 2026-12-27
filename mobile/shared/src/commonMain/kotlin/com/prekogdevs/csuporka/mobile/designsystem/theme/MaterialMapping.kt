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
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = honeyContainer,
        onPrimaryContainer = honeyText,
        inversePrimary = inversePrimary,
        secondary = honey,
        onSecondary = onHoney,
        secondaryContainer = honeyContainer,
        onSecondaryContainer = onSurface,
        tertiary = sage,
        onTertiary = onPrimary,
        tertiaryContainer = sageContainer,
        onTertiaryContainer = sage,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surface,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = rust,
        onError = onRust,
        errorContainer = rustContainer,
        onErrorContainer = rust,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surface,
        surfaceDim = surfaceVariant,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceVariant,
        surfaceContainerHighest = surfaceVariant,
        primaryFixed = honeyContainer,
        primaryFixedDim = honeyLight,
        onPrimaryFixed = onHoney,
        onPrimaryFixedVariant = honeyTextFixed,
        secondaryFixed = honeyContainer,
        secondaryFixedDim = honeyLight,
        onSecondaryFixed = onHoney,
        onSecondaryFixedVariant = honeyTextFixed,
        tertiaryFixed = sageContainer,
        tertiaryFixedDim = sageContainer,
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
