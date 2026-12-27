package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppDialogUiTest {

    private val calls = mutableListOf<String>()

    private fun ComposeUiTest.showDialog() {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppDialog(
                    title = TITLE,
                    body = BODY,
                    confirmLabel = CONFIRM,
                    cancelLabel = CANCEL,
                    onConfirm = { calls += CONFIRM },
                    onCancel = { calls += CANCEL },
                )
            }
        }
    }

    @Test
    fun tappingConfirm_callsOnlyConfirm() = runComposeUiTest {
        showDialog()

        onNodeWithText(CONFIRM).performClick()

        assertThat(calls).containsExactly(CONFIRM)
    }

    @Test
    fun tappingCancel_callsOnlyCancel() = runComposeUiTest {
        showDialog()

        onNodeWithText(CANCEL).performClick()

        assertThat(calls).containsExactly(CANCEL)
    }

    @Test
    fun tappingOutsideTheDialog_countsAsCancel() = runComposeUiTest {
        showDialog()

        onNode(isDialog()).performTouchInput { click(Offset(10f, 10f)) }

        assertThat(calls).containsExactly(CANCEL)
    }

    @Test
    fun tappingTheDialogsText_doesNotCancel() = runComposeUiTest {
        showDialog()

        onNodeWithText(BODY).performClick()

        assertThat(calls).containsExactly()
    }

    private companion object {
        const val TITLE = "Törlöd a receptet?"
        const val BODY = "A Lencsefőzelék fasírttal végleg kikerül a háztartás receptjei közül."
        const val CONFIRM = "Törlés"
        const val CANCEL = "Mégse"
    }
}
