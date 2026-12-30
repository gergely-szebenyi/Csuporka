package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEqualTo
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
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

    @Test
    fun aRow_stands24FromBothEdges() = runComposeUiTest {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                Box(Modifier.width(320.dp).testTag(SCREEN)) { AppListRow(title = TITLE, icon = CsuporkaIcons.bell, onClick = {}) }
            }
        }

        val screen = onNodeWithTag(SCREEN).getUnclippedBoundsInRoot()
        val row = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        (row.left - screen.left).assertIsEqualTo(24.dp, "the space before the row")
        (screen.right - row.right).assertIsEqualTo(24.dp, "the space after the row")
    }

    private companion object {
        const val SCREEN = "screen"
        const val TITLE = "Értesítések"
    }
}
