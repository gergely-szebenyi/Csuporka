package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

// Test tags: plain boxes carry no text or description to find them by.
private const val TOKEN_BOX = "tokenBg"
private const val MATERIAL_BOX = "materialBackground"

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
