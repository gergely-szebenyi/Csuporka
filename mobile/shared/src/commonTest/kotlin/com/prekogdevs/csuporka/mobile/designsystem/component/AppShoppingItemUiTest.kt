package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppShoppingItemUiTest {

    private var checked by mutableStateOf(false)

    @Test
    fun tappingTheName_checksAndUnchecksTheItem() = runComposeUiTest {
        showItem()

        onNodeWithText(NAME).performClick()
        waitForIdle()
        assertThat(checked).isTrue()
        onNodeWithText(NAME).assertIsOn()

        onNodeWithText(NAME).performClick()
        waitForIdle()
        assertThat(checked).isFalse()
        onNodeWithText(NAME).assertIsOff()
    }

    @Test
    fun screenReaders_findOneCheckboxWithTheNameAndState() = runComposeUiTest {
        checked = true
        showItem()

        onAllNodes(isToggleable()).assertCountEquals(1)
        onNodeWithText(NAME)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
            .assert(isToggleable())
    }

    private fun ComposeUiTest.showItem() {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppShoppingItem(
                    name = NAME,
                    quantity = "500 g",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
    }

    private companion object {
        const val NAME = "Lencse"
    }
}
