package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.planner.PlannerGraph
import com.prekogdevs.csuporka.mobile.planner.PlannerRoute
import com.prekogdevs.csuporka.mobile.profile.ProfileGraph
import com.prekogdevs.csuporka.mobile.profile.ProfileRoute
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.tab_planner
import com.prekogdevs.csuporka.mobile.resources.tab_profile
import com.prekogdevs.csuporka.mobile.resources.tab_shopping
import com.prekogdevs.csuporka.mobile.shopping.ShoppingGraph
import com.prekogdevs.csuporka.mobile.shopping.ShoppingRoute
import org.jetbrains.compose.resources.StringResource

/** The app's top-level tabs, each with its graph, its first screen and its label. */
internal enum class TopLevelTab(
    val graph: Any,
    val rootRoute: Any,
    val label: StringResource,
) {
    SHOPPING(ShoppingGraph, ShoppingRoute, Res.string.tab_shopping),
    PLANNER(PlannerGraph, PlannerRoute, Res.string.tab_planner),
    PROFILE(ProfileGraph, ProfileRoute, Res.string.tab_profile),
    ;

    companion object {
        /** Left to right in the bottom bar. */
        val BAR_ORDER = listOf(SHOPPING, PLANNER, PROFILE)

        /** Top to bottom in the navigation rail. */
        val RAIL_ORDER = listOf(PLANNER, SHOPPING, PROFILE)
    }
}
