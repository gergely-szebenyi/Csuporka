package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_refreshing
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppPullToRefreshUiTest {

    private var isRefreshing by mutableStateOf(false)
    private var refreshCount = 0

    @Test
    fun pullPastTheThreshold_refreshesAndKeepsTheIndicatorUntilDone() = runComposeUiTest {
        showList()

        pull(distanceDp = 400)

        assertThat(refreshCount).isEqualTo(1)
        onNodeWithText(string(Res.string.designsystem_refreshing)).assertIsDisplayed()

        isRefreshing = false
        mainClock.advanceTimeBy(1_000)
        waitForIdle()

        onNodeWithText(string(Res.string.designsystem_refreshing)).assertDoesNotExist()
    }

    @Test
    fun shortPull_doesNotRefreshAndTheIndicatorGoesAway() = runComposeUiTest {
        showList()

        pull(distanceDp = 60)

        assertThat(refreshCount).isEqualTo(0)
        onNodeWithText(string(Res.string.designsystem_refreshing)).assertDoesNotExist()
    }

    private fun ComposeUiTest.showList() {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppPullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        refreshCount++
                        isRefreshing = true
                    },
                    modifier = Modifier.size(width = 360.dp, height = 600.dp).testTag(LIST_TAG),
                ) {
                    Box(Modifier.verticalScroll(rememberScrollState())) {
                        Text("Lencsefőzelék", Modifier.fillMaxWidth().height(1_000.dp))
                    }
                }
            }
        }
    }

    /** Pulls the list down by [distanceDp] from its top, lets go and waits for it to settle. */
    private fun ComposeUiTest.pull(distanceDp: Int) {
        onNodeWithTag(LIST_TAG).performTouchInput {
            swipeDown(startY = top + 1f, endY = top + 1f + distanceDp.dp.toPx(), durationMillis = 500)
        }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    private companion object {
        /** The test needs the list's bounds to swipe from its top; it has no text of its own. */
        const val LIST_TAG = "pull-to-refresh-list"
    }
}
