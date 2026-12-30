package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_back
import com.prekogdevs.csuporka.mobile.resources.designsystem_close
import kotlin.test.Test

private const val EDIT = "Szerkesztés"
private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

@OptIn(ExperimentalTestApi::class)
class AppIconButtonUiTest {

    @Test
    fun iconButton_isDrawn44_andTakesTouchesIn48By48() = runComposeUiTest {
        setContent { EditButton(onClick = {}) }

        onNodeWithContentDescription(EDIT)
            .assertWidthIsEqualTo(44.dp)
            .assertTouchWidthIsEqualTo(48.dp)
            .assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun tapTwoPointsOutsideTheDrawnEdge_clicksTheButton() = runComposeUiTest {
        var taps = 0
        setContent { EditButton(onClick = { taps++ }) }

        // 2 points out is exactly the edge of the 48-point area, where pixel rounding decides;
        // the tap goes to the outermost pixel inside it.
        onNodeWithContentDescription(EDIT).performTouchInput {
            click(Offset(x = -2.dp.toPx() + 1f, y = centerY))
        }

        assertThat(taps).isEqualTo(1)
    }

    @Test
    fun disabledButton_ignoresTaps_andSaysSo() = runComposeUiTest {
        var taps = 0
        setContent { EditButton(onClick = { taps++ }, enabled = false) }

        onNodeWithContentDescription(EDIT).assertIsNotEnabled().performTouchInput { click() }

        assertThat(taps).isEqualTo(0)
    }

    @Test
    fun backTopBar_backButtonIsLabelledVissza() = runComposeUiTest {
        var backs = 0
        setContent { CsuporkaTheme(darkTheme = false) { AppBackTopBar(onBackClick = { backs++ }) } }

        onNodeWithContentDescription(string(Res.string.designsystem_back)).assert(isButton).performClick()

        assertThat(backs).isEqualTo(1)
    }

    @Test
    fun closeTopBar_closeButtonIsLabelledBezaras() = runComposeUiTest {
        var closes = 0
        setContent { CsuporkaTheme(darkTheme = false) { AppCloseTopBar(onCloseClick = { closes++ }) } }

        onNodeWithContentDescription(string(Res.string.designsystem_close)).assert(isButton).performClick()

        assertThat(closes).isEqualTo(1)
    }
}

/** An icon button with room around it, so a tap just outside its drawn edge lands on nothing else. */
@Composable
private fun EditButton(onClick: () -> Unit, enabled: Boolean = true) {
    CsuporkaTheme(darkTheme = false) {
        Box(Modifier.padding(24.dp)) {
            AppIconButton(icon = CsuporkaIcons.pen, contentDescription = EDIT, onClick = onClick, enabled = enabled)
        }
    }
}
