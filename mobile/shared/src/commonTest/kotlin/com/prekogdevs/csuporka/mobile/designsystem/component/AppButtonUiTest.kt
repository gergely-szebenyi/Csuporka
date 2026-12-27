package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isZero
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppButtonUiTest {

    @Test
    fun disabledButton_ofEachVariant_ignoresTapsAndIsAnnouncedDisabled() = runComposeUiTest {
        var taps = 0
        setContent {
            CsuporkaTheme(darkTheme = false) {
                Column {
                    ButtonVariant.entries.forEach { variant ->
                        AppButton(text = variant.name, onClick = { taps++ }, variant = variant, enabled = false)
                    }
                }
            }
        }

        ButtonVariant.entries.forEach { variant ->
            onNodeWithText(variant.name).assertIsNotEnabled().assertHasClickAction().performClick()
        }
        assertThat(taps).isZero()
    }

    @Test
    fun reenabledButton_reportsTaps() = runComposeUiTest {
        var enabled by mutableStateOf(false)
        var taps = 0
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppButton(text = "Mentés", onClick = { taps++ }, enabled = enabled)
            }
        }

        onNodeWithText("Mentés").performClick()
        enabled = true
        waitForIdle()
        onNodeWithText("Mentés").assertIsEnabled().performClick()

        assertThat(taps).isEqualTo(1)
    }
}
