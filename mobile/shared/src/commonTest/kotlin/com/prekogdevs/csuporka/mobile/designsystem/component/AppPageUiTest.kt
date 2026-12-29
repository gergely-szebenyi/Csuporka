package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import assertk.assertThat
import assertk.assertions.isBetween
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.TABLET_WIDTH_DP
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppPageUiTest {

    @Test
    fun narrowWindow_isFilledByThePage() = runComposeUiTest {
        showPage(widthDp = NARROW_WIDTH_DP)

        assertThat(bounds(CONTENT).width).isBetween(392.dp, 394.dp)
        assertThat(bounds(TOP_BAR).width).isBetween(392.dp, 394.dp)
        assertThat((bounds(CONTENT).top - bounds(TOP_BAR).bottom)).isBetween((-1).dp, 1.dp)
    }

    @Test
    fun wideWindow_keepsThePage600WideInTheMiddle() = runComposeUiTest {
        showPage(widthDp = TABLET_WIDTH_DP)

        val window = bounds(WINDOW)
        for (part in listOf(CONTENT, TOP_BAR)) {
            val page = bounds(part)
            assertThat(page.width).isBetween(599.dp, 601.dp)
            assertThat(page.left - window.left).isBetween(109.dp, 111.dp)
            assertThat(window.right - page.right).isBetween(109.dp, 111.dp)
        }
    }

    private fun ComposeUiTest.showPage(widthDp: Int) = setContent {
        CsuporkaTheme(darkTheme = false) {
            // The width is required, because the test device can be narrower.
            Box(Modifier.requiredWidth(widthDp.dp).height(400.dp).testTag(WINDOW)) {
                AppPage(topBar = { Box(Modifier.testTag(TOP_BAR)) { AppBackTopBar(onBackClick = {}) } }) {
                    Box(Modifier.fillMaxSize().testTag(CONTENT))
                }
            }
        }
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private companion object {
        const val WINDOW = "window"
        const val TOP_BAR = "top bar"
        const val CONTENT = "content"
    }
}
