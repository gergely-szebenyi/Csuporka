package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class SizeVariantTest {

    @Test
    fun sizeVariantFor_justBelowTheBoundary_isSmall() {
        assertThat(sizeVariantFor(379.9.dp)).isEqualTo(SizeVariant.Small)
    }

    @Test
    fun sizeVariantFor_theSmallPhoneWidth_isSmall() {
        assertThat(sizeVariantFor(360.dp)).isEqualTo(SizeVariant.Small)
    }

    @Test
    fun sizeVariantFor_exactlyTheBoundary_isDefault() {
        assertThat(sizeVariantFor(380.dp)).isEqualTo(SizeVariant.Default)
    }

    @Test
    fun sizeVariantFor_theLargePhoneWidth_isDefault() {
        assertThat(sizeVariantFor(393.dp)).isEqualTo(SizeVariant.Default)
    }
}
