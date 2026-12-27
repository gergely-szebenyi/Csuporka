package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppToastUiTest {

    @Test
    fun tappingTheAction_reportsTheActionAndHidesTheToast() = runComposeUiTest {
        val hostState = SnackbarHostState()
        var result: SnackbarResult? = null
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppToastHost(hostState = hostState)
                LaunchedEffect(Unit) {
                    result = hostState.showSnackbar(message = MESSAGE, actionLabel = ACTION)
                }
            }
        }

        onNodeWithText(MESSAGE).assertIsDisplayed()
        onNodeWithText(ACTION).performClick()
        waitForIdle()

        assertThat(result).isEqualTo(SnackbarResult.ActionPerformed)
        onNodeWithText(MESSAGE).assertDoesNotExist()
    }

    private companion object {
        const val MESSAGE = "Paprikás csirke nokedlivel törölve keddről"
        const val ACTION = "Visszavonás"
    }
}
