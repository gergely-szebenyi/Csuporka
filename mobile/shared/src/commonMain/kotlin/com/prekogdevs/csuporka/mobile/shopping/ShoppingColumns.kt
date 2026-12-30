package com.prekogdevs.csuporka.mobile.shopping

import kotlin.math.abs

/**
 * How many of the groups, which have [rows] rows each, go into the first of two columns, so that the
 * columns are as equal as they can be without splitting a group. The first one is the longer one when
 * two ways are equally good.
 */
internal fun groupsInFirstColumn(rows: List<Int>): Int {
    val total = rows.sum()
    return (rows.size downTo 0).minBy { count -> abs(total - 2 * rows.take(count).sum()) }
}
