package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isGreaterThan
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBottomNav
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNavItem
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNavPotItem
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.tab_planner
import com.prekogdevs.csuporka.mobile.resources.tab_profile
import com.prekogdevs.csuporka.mobile.resources.tab_shopping
import kotlin.test.Test

// Test tags: plain boxes carry no text or description to find them by.
private const val TOKEN_BOX = "tokenBg"
private const val MATERIAL_BOX = "materialBackground"
private const val BOTTOM_NAV = "bottomNav"

@OptIn(ExperimentalTestApi::class)
class ThemeUiTest {

    @Test
    fun darkTheme_drawsTheDarkPaperColor() = runComposeUiTest {
        setContent { BackgroundBoxes(darkTheme = true) }

        assertThat(centerColor(TOKEN_BOX)).isEqualTo(Color(0xFF1E140E))
        assertThat(centerColor(MATERIAL_BOX)).isEqualTo(Color(0xFF1E140E))
    }

    @Test
    fun lightTheme_drawsTheLightPaperColor() = runComposeUiTest {
        setContent { BackgroundBoxes(darkTheme = false) }

        assertThat(centerColor(TOKEN_BOX)).isEqualTo(Color(0xFFFBF6EE))
        assertThat(centerColor(MATERIAL_BOX)).isEqualTo(Color(0xFFFBF6EE))
    }

    @Test
    fun fontScaleTwo_makesTheBottomNavTaller_andShowsEveryLabelWhole() = runComposeUiTest {
        val labels = listOf(Res.string.tab_shopping, Res.string.tab_planner, Res.string.tab_profile).map(::string)
        var fontScale by mutableFloatStateOf(1f)
        setContent { BottomNavAt(labels, fontScale) }
        val normalHeight = onNodeWithTag(BOTTOM_NAV).fetchSemanticsNode().size.height

        fontScale = 2f

        assertThat(onNodeWithTag(BOTTOM_NAV).fetchSemanticsNode().size.height).isGreaterThan(normalHeight)
        for (label in labels) {
            onNode(hasText(label) and isSelectable()).assertIsDisplayed()
            val text = onNode(hasText(label) and hasAnyAncestor(isSelectable()), useUnmergedTree = true)
                .fetchSemanticsNode()
            val layouts = mutableListOf<TextLayoutResult>()
            checkNotNull(text.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts))
            assertThat(layouts.single().hasVisualOverflow, "$label is cut off").isFalse()
        }
    }

    private fun ComposeUiTest.centerColor(tag: String): Color {
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        return pixels[pixels.width / 2, pixels.height / 2]
    }
}

/** The paper color through the design system's token and through the Material mapping. */
@Composable
private fun BackgroundBoxes(darkTheme: Boolean) {
    CsuporkaTheme(darkTheme = darkTheme) {
        Column {
            Box(Modifier.size(40.dp).background(CsuporkaTheme.colors.background).testTag(TOKEN_BOX))
            Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.background).testTag(MATERIAL_BOX))
        }
    }
}

/** A bottom bar with the three tabs' [labels], 393 points wide as in Figma, at [fontScale]. */
@Composable
private fun BottomNavAt(labels: List<String>, fontScale: Float) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        CsuporkaTheme(darkTheme = false) {
            AppBottomNav(Modifier.width(393.dp).testTag(BOTTOM_NAV)) {
                AppNavItem(labels[0], CsuporkaIcons.cart, false, {}, Modifier.weight(1f))
                AppNavPotItem(labels[1], true, {}, Modifier.weight(1f))
                AppNavItem(labels[2], CsuporkaIcons.user, false, {}, Modifier.weight(1f))
            }
        }
    }
}
