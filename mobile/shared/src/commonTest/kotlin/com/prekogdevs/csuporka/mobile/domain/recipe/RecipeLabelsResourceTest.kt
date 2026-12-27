package com.prekogdevs.csuporka.mobile.domain.recipe

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.string
import kotlin.test.Test

// A `*ResourceTest`: it reads string resources, which the Android host run cannot, so it runs only on
// a device, an emulator or the iOS simulator.
class RecipeLabelsResourceTest {

    @Test
    fun everyCategory_hasItsHungarianLabel() {
        assertThat(Category.entries.map { string(it.label) })
            .isEqualTo(listOf("Főzelék", "Hús", "Hal", "Rizs", "Krumpli", "Tészta"))
    }

    @Test
    fun everyMeasurementUnit_hasItsHungarianLabel() {
        assertThat(MeasurementUnit.entries.map { string(it.label) })
            .isEqualTo(listOf("g", "dkg", "kg", "ml", "dl", "l", "db", "ek", "tk", "kk", "csipet"))
    }

    @Test
    fun pinch_readsCsipet() {
        assertThat(string(MeasurementUnit.PINCH.label)).isEqualTo("csipet")
    }
}
