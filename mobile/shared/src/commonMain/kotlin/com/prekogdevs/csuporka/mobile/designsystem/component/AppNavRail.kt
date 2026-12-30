package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** Figma "Nav Rail": 108 wide, 56 above the first item and 26 between items (no tokens). */
internal val NavRailWidth = 108.dp
private val RailTopPadding = 56.dp
private val RailItemSpacing = 26.dp

/**
 * The tablet's navigation (Figma "Nav Rail"): a 108-wide column of paper, full height, with the
 * ink line along its end edge and [content] from the top. Give each item `Modifier.fillMaxWidth()`
 * and [NavPlacement.Rail].
 *
 * The rail takes the system bars on its start, top and bottom itself: the room above the first
 * item is Figma's 56 or the status bar's inset, whichever is larger (D39).
 */
@Composable
internal fun AppNavRail(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = CsuporkaTheme.colors
    val line = CsuporkaTheme.strokes.line
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.background)
            .drawBehind {
                val x = size.width - line.toPx() / 2
                drawLine(colors.onSurface, Offset(x, 0f), Offset(x, size.height), line.toPx())
            }
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
                    .union(WindowInsets(top = RailTopPadding))
            )
            .width(NavRailWidth),
        verticalArrangement = Arrangement.spacedBy(RailItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun NavRailPreview(darkTheme: Boolean, active: Int) {
    CsuporkaPreview(darkTheme = darkTheme) {
        AppNavRail(Modifier.height(480.dp)) {
            val item = Modifier.fillMaxWidth()
            AppNavPotItem("Tervező", active == 0, {}, item, NavPlacement.Rail)
            AppNavItem("Bevásárlás", CsuporkaIcons.cart, active == 1, {}, item, NavPlacement.Rail)
            AppNavItem("Profil", CsuporkaIcons.user, active == 2, {}, item, NavPlacement.Rail)
        }
    }
}

@Preview(name = "Nav Rail, Tervező, light")
@Composable
private fun NavRailPlannerLightPreview() = NavRailPreview(darkTheme = false, active = 0)

@Preview(name = "Nav Rail, Tervező, dark")
@Composable
private fun NavRailPlannerDarkPreview() = NavRailPreview(darkTheme = true, active = 0)

@Preview(name = "Nav Rail, Bevásárlás, light")
@Composable
private fun NavRailShoppingLightPreview() = NavRailPreview(darkTheme = false, active = 1)

@Preview(name = "Nav Rail, Profil, dark")
@Composable
private fun NavRailProfileDarkPreview() = NavRailPreview(darkTheme = true, active = 2)
