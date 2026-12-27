package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppToggleUiTest {

    @Test
    fun tappingAnEnabledToggle_switchesItOnThenOff_andReportsEachState() = runComposeUiTest {
        val reported = mutableListOf<Boolean>()
        var checked by mutableStateOf(false)
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppToggle(checked = checked, onCheckedChange = {
                    checked = it
                    reported += it
                })
            }
        }
        val toggle = onNode(isToggleable())

        toggle.assertIsOff()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .performClick()
        toggle.assertIsOn().performClick()
        toggle.assertIsOff()

        assertThat(reported).containsExactly(true, false)
    }

    @Test
    fun tappingADisabledToggle_leavesItOff() = runComposeUiTest {
        val reported = mutableListOf<Boolean>()
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppToggle(checked = false, onCheckedChange = { reported += it }, enabled = false)
            }
        }
        val toggle = onNode(isToggleable())

        toggle.assertIsNotEnabled().performClick()

        toggle.assertIsOff()
        assertThat(reported).isEmpty()
    }
}
