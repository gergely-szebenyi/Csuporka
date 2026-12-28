package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppNavPotItemUiTest {

    @Test
    fun tappingTheRaisedPotAboveTheBar_selectsTheTab() = runComposeUiTest {
        var clicks by mutableIntStateOf(0)
        setContent {
            CsuporkaTheme(darkTheme = false) {
                Column {
                    Spacer(Modifier.height(80.dp))
                    AppBottomNav {
                        AppNavPotItem("Tervező", selected = false, onClick = { clicks++ }, Modifier.weight(1f))
                    }
                }
            }
        }
        val tab = onNode(hasText("Tervező") and isSelectable())
        val bounds = tab.fetchSemanticsNode().boundsInRoot
        // 20 points above the item, where only the raised circle is.
        val aboveTheItem = Offset(bounds.center.x, bounds.top - 20.dp.value * density.density)

        onRoot().performTouchInput { click(aboveTheItem) }

        assertThat(clicks).isEqualTo(1)
    }
}
