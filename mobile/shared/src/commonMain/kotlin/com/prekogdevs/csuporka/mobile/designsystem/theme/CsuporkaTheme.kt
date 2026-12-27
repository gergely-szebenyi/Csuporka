package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalWindowInfo

internal val LocalCsuporkaColors = staticCompositionLocalOf { LightColors }

/** Whether [CsuporkaTheme] shows the dark theme; the multi-color images pick their file by it. */
internal val LocalCsuporkaIsDark = staticCompositionLocalOf { false }
internal val LocalCsuporkaTypography = staticCompositionLocalOf<CsuporkaTypography> {
    error("CsuporkaTypography is provided by CsuporkaTheme")
}
internal val LocalCsuporkaSpacing = staticCompositionLocalOf { CsuporkaSpacing() }
internal val LocalCsuporkaRadius = staticCompositionLocalOf { CsuporkaRadius() }
internal val LocalCsuporkaStrokes = staticCompositionLocalOf { CsuporkaStrokes() }
internal val LocalCsuporkaLayout = staticCompositionLocalOf { CsuporkaLayout() }
internal val LocalCsuporkaShadows = staticCompositionLocalOf { csuporkaShadows(LightColors) }

/** Which phone sizes the components use; set by [CsuporkaTheme] from the window width (D10). */
internal val LocalSizeVariant = staticCompositionLocalOf { SizeVariant.Default }

/** Whether the design system's animations are instant (D19). Tests provide it directly. */
internal val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * The app's theme: the Figma tokens through [CsuporkaTheme]'s accessors, on top of a
 * [MaterialTheme] filled from the same tokens (D7). It follows the system's dark mode (D5);
 * previews and tests pass [darkTheme] explicitly.
 */
@Composable
internal fun CsuporkaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val fonts = csuporkaFontFamilies()
    val typography = remember(fonts) { csuporkaTypography(fonts) }
    val shadows = remember(colors) { csuporkaShadows(colors) }
    val colorScheme = remember(colors, darkTheme) { colors.toMaterialColorScheme(darkTheme) }
    val materialTypography = remember(typography) { typography.toMaterialTypography() }
    val sizeVariant = sizeVariantFor(LocalWindowInfo.current.containerDpSize.width)
    val reducedMotion = rememberReducedMotion()

    CompositionLocalProvider(
        LocalCsuporkaIsDark provides darkTheme,
        LocalCsuporkaColors provides colors,
        LocalCsuporkaTypography provides typography,
        LocalCsuporkaShadows provides shadows,
        LocalSizeVariant provides sizeVariant,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = materialTypography, content = content)
    }
}

/** The tokens of the surrounding [CsuporkaTheme]: `CsuporkaTheme.colors.onSurface`. */
internal object CsuporkaTheme {
    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalCsuporkaIsDark.current

    val colors: CsuporkaColors
        @Composable @ReadOnlyComposable get() = LocalCsuporkaColors.current

    val typography: CsuporkaTypography
        @Composable @ReadOnlyComposable get() = LocalCsuporkaTypography.current

    val spacing: CsuporkaSpacing
        @Composable @ReadOnlyComposable get() = LocalCsuporkaSpacing.current

    val radius: CsuporkaRadius
        @Composable @ReadOnlyComposable get() = LocalCsuporkaRadius.current

    val strokes: CsuporkaStrokes
        @Composable @ReadOnlyComposable get() = LocalCsuporkaStrokes.current

    val layout: CsuporkaLayout
        @Composable @ReadOnlyComposable get() = LocalCsuporkaLayout.current

    val shadows: CsuporkaShadows
        @Composable @ReadOnlyComposable get() = LocalCsuporkaShadows.current

    val sizeVariant: SizeVariant
        @Composable @ReadOnlyComposable get() = LocalSizeVariant.current

    val reducedMotion: Boolean
        @Composable @ReadOnlyComposable get() = LocalReducedMotion.current
}
