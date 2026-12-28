package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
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
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * The app's top-level tabs, each with its graph, its first screen, its label and its icon.
 * Tervező has no [icon]: its Nav Pot Item draws the logo.
 */
internal enum class TopLevelTab(
    val graph: Any,
    val rootRoute: Any,
    val label: StringResource,
    val icon: DrawableResource?,
) {
    SHOPPING(ShoppingGraph, ShoppingRoute, Res.string.tab_shopping, CsuporkaIcons.cart),
    PLANNER(PlannerGraph, PlannerRoute, Res.string.tab_planner, null),
    PROFILE(ProfileGraph, ProfileRoute, Res.string.tab_profile, CsuporkaIcons.user),
    ;

    companion object {
        /** Left to right in the bottom bar. */
        val BAR_ORDER = listOf(SHOPPING, PLANNER, PROFILE)

        /** Top to bottom in the navigation rail. */
        val RAIL_ORDER = listOf(PLANNER, SHOPPING, PROFILE)
    }
}
