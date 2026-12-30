package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class AppPanesTest {

    @Test
    fun panes_needRoomFor680dp() {
        assertThat(hasRoomForPanes(680.dp, fontScale = 1f)).isTrue()
        assertThat(hasRoomForPanes(679.dp, fontScale = 1f)).isFalse()
    }

    @Test
    fun largerText_needsMoreRoom() {
        // 820dp wide, as Figma's tablet, less the rail.
        assertThat(hasRoomForPanes(712.dp, fontScale = 1f)).isTrue()
        assertThat(hasRoomForPanes(712.dp, fontScale = 1.5f)).isFalse()
        assertThat(hasRoomForPanes(1020.dp, fontScale = 1.5f)).isTrue()
    }
}
