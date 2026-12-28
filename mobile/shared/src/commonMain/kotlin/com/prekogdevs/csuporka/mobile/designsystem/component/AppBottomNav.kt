package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalSizeVariant
import com.prekogdevs.csuporka.mobile.designsystem.theme.SizeVariant

/** Figma "Bottom Nav": the room below the items, which holds the home indicator (no tokens). */
private val LargeBottomPadding = 18.dp
private val SmallBottomPadding = 10.dp

/**
 * The phone's navigation bar (Figma "Bottom Nav"): paper with the ink line along its top, and
 * [content] in one row below 12 of padding (Small: 10). Give each item `Modifier.weight(1f)`, as
 * Figma does. The Nav Pot Item's circle rises above the bar.
 *
 * The bar takes the bottom system bar itself: the room below the items is Figma's 18 (Small: 10)
 * or the system bar's inset, whichever is larger (D39). Figma's Large and Small sizes follow
 * `CsuporkaTheme.sizeVariant` (D10). The bar grows with large text (D11).
 */
@Composable
internal fun AppBottomNav(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val small = CsuporkaTheme.sizeVariant == SizeVariant.Small
    val colors = CsuporkaTheme.colors
    val line = CsuporkaTheme.strokes.line
    val bottomPadding = if (small) SmallBottomPadding else LargeBottomPadding
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .drawBehind {
                val y = line.toPx() / 2
                drawLine(colors.onSurface, Offset(0f, y), Offset(size.width, y), line.toPx())
            }
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                    .union(WindowInsets(bottom = bottomPadding))
            )
            .padding(top = if (small) CsuporkaTheme.spacing.space10 else CsuporkaTheme.spacing.space12),
        verticalAlignment = Alignment.Top,
        content = content,
    )
}

@Composable
private fun BottomNavPreviewContent(active: Int) {
    // Room above the bar for the raised pot, as on a screen.
    Column {
        Spacer(Modifier.height(CsuporkaTheme.spacing.space40))
        AppBottomNav {
            AppNavItem("Bevásárlás", CsuporkaIcons.cart, active == 0, {}, Modifier.weight(1f))
            AppNavPotItem("Tervező", active == 1, {}, Modifier.weight(1f))
            AppNavItem("Profil", CsuporkaIcons.user, active == 2, {}, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomNavPreview(darkTheme: Boolean, small: Boolean, active: Int) {
    CsuporkaPreview(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalSizeVariant provides if (small) SizeVariant.Small else SizeVariant.Default) {
            Box(Modifier.width(if (small) 360.dp else 393.dp)) { BottomNavPreviewContent(active) }
        }
    }
}

@Preview(name = "Bottom Nav, Large, Tervező, light")
@Composable
private fun BottomNavLargePlannerLightPreview() = BottomNavPreview(darkTheme = false, small = false, active = 1)

@Preview(name = "Bottom Nav, Large, Tervező, dark")
@Composable
private fun BottomNavLargePlannerDarkPreview() = BottomNavPreview(darkTheme = true, small = false, active = 1)

@Preview(name = "Bottom Nav, Large, Bevásárlás, light")
@Composable
private fun BottomNavLargeShoppingLightPreview() = BottomNavPreview(darkTheme = false, small = false, active = 0)

@Preview(name = "Bottom Nav, Large, Profil, dark")
@Composable
private fun BottomNavLargeProfileDarkPreview() = BottomNavPreview(darkTheme = true, small = false, active = 2)

@Preview(name = "Bottom Nav, Small, Bevásárlás, light")
@Composable
private fun BottomNavSmallShoppingLightPreview() = BottomNavPreview(darkTheme = false, small = true, active = 0)

@Preview(name = "Bottom Nav, Small, Tervező, dark")
@Composable
private fun BottomNavSmallPlannerDarkPreview() = BottomNavPreview(darkTheme = true, small = true, active = 1)
