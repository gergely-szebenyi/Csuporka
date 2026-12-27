package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppTextFieldUiTest {

    @Test
    fun typingIntoField_showsTheTextAndPutsItInTheState() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppTextField(state = state, label = LABEL)
            }
        }

        onNodeWithContentDescription(LABEL).performTextInput("Teszt család")

        onNodeWithContentDescription(LABEL).assert(hasText("Teszt család"))
        assertThat(state.text.toString()).isEqualTo("Teszt család")
    }

    @Test
    fun fieldInError_showsTheMessageAndAnnouncesItWithTheField() = runComposeUiTest {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppTextField(state = TextFieldState(), label = LABEL, isError = true, errorMessage = MESSAGE)
            }
        }

        onNodeWithText(MESSAGE).assertIsDisplayed()
        onNodeWithContentDescription(LABEL)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, MESSAGE))
    }

    private companion object {
        const val LABEL = "Háztartás neve"
        const val MESSAGE = "Add meg a recept nevét."
    }
}
