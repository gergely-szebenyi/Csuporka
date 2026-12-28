package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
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
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppListRowUiTest {

    private var checked by mutableStateOf(false)

    @Test
    fun tappingTheTitle_switchesTheToggleAsOneSwitch() = runComposeUiTest {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                AppListRow(
                    title = TITLE,
                    icon = CsuporkaIcons.bell,
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
        onAllNodes(isToggleable()).assertCountEquals(1)
        onNodeWithText(TITLE)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOff()

        onNodeWithText(TITLE).performClick()
        waitForIdle()

        assertThat(checked).isTrue()
        onNodeWithText(TITLE).assertIsOn()
    }

    private companion object {
        const val TITLE = "Értesítések"
    }
}
