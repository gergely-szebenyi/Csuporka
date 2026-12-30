package com.prekogdevs.csuporka.mobile.shopping

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ShoppingColumnsTest {

    @Test
    fun groups_areSharedWhereTheColumnsAreMostEqual() {
        assertThat(groupsInFirstColumn(listOf(6, 2, 5, 5))).isEqualTo(2)
        assertThat(groupsInFirstColumn(listOf(1, 10))).isEqualTo(1)
        assertThat(groupsInFirstColumn(listOf(2, 2, 9))).isEqualTo(2)
    }

    @Test
    fun whenTwoWaysAreEquallyGood_theFirstColumnIsLonger() {
        assertThat(groupsInFirstColumn(listOf(3, 3, 3))).isEqualTo(2)
    }

    @Test
    fun oneGroup_isInTheFirstColumn_andNoGroupsAreFine() {
        assertThat(groupsInFirstColumn(listOf(4))).isEqualTo(1)
        assertThat(groupsInFirstColumn(emptyList())).isEqualTo(0)
    }
}
