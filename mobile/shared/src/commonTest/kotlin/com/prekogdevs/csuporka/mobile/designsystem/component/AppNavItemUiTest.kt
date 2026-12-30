package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppNavItemUiTest {

    @Test
    fun aPress_doesNotReachTheSidesOfTheItem() = runComposeUiTest {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                Column(Modifier.width(131.dp)) {
                    Spacer(Modifier.height(80.dp))
                    AppBottomNav {
                        AppNavItem("Profil", CsuporkaIcons.user, selected = false, onClick = {}, Modifier.weight(1f))
                    }
                }
            }
        }
        val tab = onNode(hasText("Profil") and isSelectable())
        fun besideTheIcon() = tab.captureToImage().toPixelMap().let { pixels ->
            pixels[(12 * density.density).toInt(), pixels.height / 2]
        }
        val before = besideTheIcon()

        tab.performTouchInput { down(center) }
        mainClock.advanceTimeBy(1_000)

        assertThat(besideTheIcon()).isEqualTo(before)
    }
}
