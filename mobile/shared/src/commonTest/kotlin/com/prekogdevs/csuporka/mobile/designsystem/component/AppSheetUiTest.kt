package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import com.prekogdevs.csuporka.mobile.app.WithWindowWidth
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalReducedMotion
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_close
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppSheetUiTest {

    private var dismissed = 0

    private fun ComposeUiTest.showSheet(reducedMotion: Boolean = true, widthDp: Int = 393) {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                    WithWindowWidth(widthDp) {
                        AppSheet(onDismissRequest = { dismissed++ }) {
                            AppSheetHeader(title = TITLE)
                            Text(CONTENT, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.contentTop(): Dp =
        onNodeWithText(CONTENT).getUnclippedBoundsInRoot().top

    /** Lets the sheet's window lay out and its opening effect start. */
    private fun ComposeUiTest.startOpening() {
        repeat(STARTUP_FRAMES) { mainClock.advanceTimeByFrame() }
    }

    @Test
    fun withReducedMotion_theSheetIsOpenAtOnce() = runComposeUiTest {
        mainClock.autoAdvance = false
        showSheet(reducedMotion = true)

        startOpening()
        val topAtStart = contentTop()
        mainClock.advanceTimeBy(1_000)

        assertThat(contentTop()).isEqualTo(topAtStart)
    }

    @Test
    fun withoutReducedMotion_theSheetIsMovingAt125msAndOpenAt250ms() = runComposeUiTest {
        mainClock.autoAdvance = false
        showSheet(reducedMotion = false)

        startOpening()
        mainClock.advanceTimeBy(SheetOpenMillis / 2L)
        val topAtHalf = contentTop()
        mainClock.advanceTimeBy(SheetOpenMillis / 2L + SLACK_MILLIS)
        val topAtEnd = contentTop()
        mainClock.advanceTimeBy(1_000)
        val topLater = contentTop()

        assertThat(topAtHalf).isGreaterThan(topAtEnd)
        assertThat(topAtEnd).isEqualTo(topLater)
    }

    @Test
    fun closingTheSheet_callsBackOnce() = runComposeUiTest {
        showSheet(reducedMotion = false)

        onNodeWithContentDescription(string(Res.string.designsystem_close))
            .performSemanticsAction(SemanticsActions.Dismiss)
        waitForIdle()

        assertThat(dismissed).isEqualTo(1)
    }

    @Test
    fun inAWideWindow_theSheetIsACard520Wide() = runComposeUiTest {
        showSheet(widthDp = 820)

        val content = onNodeWithText(CONTENT).getUnclippedBoundsInRoot()
        val window = onAllNodes(isRoot()).onLast().getUnclippedBoundsInRoot()

        // A phone that runs this test has a real window narrower than the card: it fills that.
        val roomForCard = window.right - window.left - CARD_MARGIN * 2
        assertThat(content.right - content.left).isEqualTo(minOf(520.dp, roomForCard))
    }

    @Test
    fun card_closesThroughItsHandlesActions() = runComposeUiTest {
        showSheet(widthDp = 820)

        val handle = onNodeWithContentDescription(string(Res.string.designsystem_close))
        handle.performSemanticsAction(SemanticsActions.OnClick)
        assertThat(dismissed).isEqualTo(1)
        handle.performSemanticsAction(SemanticsActions.Dismiss)
        assertThat(dismissed).isEqualTo(2)
    }

    @Test
    fun card_closesOnATapOutside_andNotOnATapInside() = runComposeUiTest {
        showSheet(widthDp = 820)

        onNodeWithText(TITLE).performTouchInput { click() }
        assertThat(dismissed).isEqualTo(0)

        // Above the title and the handle there is only the scrim.
        onNodeWithText(TITLE).performTouchInput { click(Offset(centerX, -100.dp.toPx())) }
        assertThat(dismissed).isEqualTo(1)
    }

    private companion object {
        const val TITLE = "Mit főzzünk?"
        const val CONTENT = "Tartalom"
        const val STARTUP_FRAMES = 3

        /** The space kept free on each side of the card. */
        val CARD_MARGIN = 24.dp

        /** Covers the frames between the opening effect's start and our first measurement. */
        const val SLACK_MILLIS = 50L
    }
}
