package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LightColors
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalReducedMotion
import kotlin.math.roundToInt
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppLoadingUiTest {

    @Test
    fun loading_showsTheCaption() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            CsuporkaTheme(darkTheme = false) { AppLoading(caption = CAPTION) }
        }
        mainClock.advanceTimeByFrame()

        onNodeWithText(CAPTION).assertIsDisplayed()
    }

    @Test
    fun wave_runsAlongTheHoneysTop() = runComposeUiTest {
        showPot(reducedMotion = false)

        assertThat(colorAtTheProbe()).isEqualTo(LightColors.surface)
        mainClock.advanceTimeBy(HALF_WAVE_MILLIS)
        assertThat(colorAtTheProbe()).isEqualTo(LightColors.honey)
    }

    @Test
    fun honey_staysAsDrawnUnderReducedMotion() = runComposeUiTest {
        showPot(reducedMotion = true)

        mainClock.advanceTimeBy(HALF_WAVE_MILLIS)
        assertThat(colorAtTheProbe()).isEqualTo(LightColors.surface)
    }

    /**
     * The honey moves forever, so the clock only moves when a test moves it. The pot is drawn at
     * twice its size, so the probe is clear of the edges' smoothing.
     */
    private fun ComposeUiTest.showPot(reducedMotion: Boolean) {
        mainClock.autoAdvance = false
        setContent {
            CsuporkaTheme(darkTheme = false) {
                CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                    LoadingPot(Modifier.size(240.dp).testTag(POT_TAG))
                }
            }
        }
        mainClock.advanceTimeByFrame()
    }

    /**
     * The color at x 60, y 78.5 of the pot's 120 units. There the drawn honey's top is at 80, so
     * the point is above it. The moving wave's top is at 84 at the start, below the point, and
     * at 74 half a wave later, above it.
     */
    private fun ComposeUiTest.colorAtTheProbe(): Color {
        val pixels = onNodeWithTag(POT_TAG).captureToImage().toPixelMap()
        val unit = pixels.width / 120f
        return pixels[(60 * unit).roundToInt(), (78.5f * unit).roundToInt()]
    }

    private companion object {
        const val CAPTION = "Betöltjük a hetet…"
        /** Set by the test on the pot, which has no text or label of its own. */
        const val POT_TAG = "pot"
        const val HALF_WAVE_MILLIS = 750L
    }
}
