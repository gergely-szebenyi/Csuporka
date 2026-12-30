package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Where a navigation item sits: in the Bottom Nav or in the Nav Rail. */
internal enum class NavPlacement {
    /** The phone's Bottom Nav, in Figma's Large or Small size by `CsuporkaTheme.sizeVariant`. */
    Bar,

    /** The tablet's Nav Rail. */
    Rail,
}

/** Figma "Nav Item": a 24 icon, and 4 between the parts in the bar, 5 in the rail (no tokens). */
private val NavIconSize = 24.dp
private val NavUnderlineWidth = 46.dp
private val NavUnderlineHeight = 6.dp
private val BarItemGap = 4.dp
private val RailItemGap = 5.dp

/** The press reaches this far from the item's center: around the icon and the label, inside the bar. */
private val NavPressRadius = 28.dp

/** The smallest a label shrinks to when the system text size makes it wider than its item (D42). */
private val NavLabelMinFontSize = 6.sp

/** The gap between an item's parts in [placement]. */
internal fun navItemGap(placement: NavPlacement): Dp = when (placement) {
    NavPlacement.Bar -> BarItemGap
    NavPlacement.Rail -> RailItemGap
}

/**
 * One tab of the navigation (Figma "Nav Item"): the [icon] above the [label]. The selected item
 * is ink with the honey Nav Underline below its label; the others are muted. The underline's room
 * is kept on every item, so the bar does not change height when the tab changes (D40).
 *
 * The whole item is the tab: screen readers announce only the [label], as a tab, with its
 * selected state.
 */
@Composable
internal fun AppNavItem(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placement: NavPlacement = NavPlacement.Bar,
) {
    NavItemColumn(selected, onClick, placement, modifier) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = navContentColor(selected),
            modifier = Modifier.size(NavIconSize),
        )
        NavLabelAndUnderline(label, selected)
    }
}

/**
 * The column every navigation item shares: selectable as one tab, centered, with the gap of
 * [placement]. The press shows as [indication]; with [interactionSource] another part, the pot's
 * circle, can show it instead.
 */
@Composable
internal fun NavItemColumn(
    selected: Boolean,
    onClick: () -> Unit,
    placement: NavPlacement,
    modifier: Modifier,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = ripple(bounded = false, radius = NavPressRadius),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = indication,
            role = Role.Tab,
            onClick = onClick,
        ),
        verticalArrangement = Arrangement.spacedBy(navItemGap(placement)),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/** Ink for the selected item, muted for the others. */
@Composable
internal fun navContentColor(selected: Boolean) =
    if (selected) CsuporkaTheme.colors.onSurface else CsuporkaTheme.colors.onSurfaceVariant

/**
 * The label, and below it the honey underline when [selected], or its empty room when not. The
 * label grows with the system text size, on one line; if it gets wider than the item, it shrinks
 * just enough to fit (D42).
 */
@Composable
internal fun NavLabelAndUnderline(label: String, selected: Boolean) {
    val style = CsuporkaTheme.typography.labelSmall
    Text(
        text = label,
        style = style,
        color = navContentColor(selected),
        textAlign = TextAlign.Center,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = NavLabelMinFontSize, maxFontSize = style.fontSize),
    )
    Box(Modifier.width(NavUnderlineWidth)) {
        if (selected) {
            Image(
                painter = painterResource(CsuporkaIcons.Decor.navUnderline),
                contentDescription = null,
                colorFilter = ColorFilter.tint(CsuporkaTheme.colors.honey),
                modifier = Modifier.size(NavUnderlineWidth, NavUnderlineHeight),
            )
        } else {
            Box(Modifier.size(NavUnderlineWidth, NavUnderlineHeight))
        }
    }
}

@Composable
private fun NavItemPreviewContent() {
    Row(horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        AppNavItem("Bevásárlás", CsuporkaIcons.cart, selected = true, onClick = {}, Modifier.width(90.dp))
        AppNavItem("Bevásárlás", CsuporkaIcons.cart, selected = false, onClick = {}, Modifier.width(90.dp))
    }
}

@Preview(name = "Nav Item, active and inactive, light")
@Composable
private fun NavItemLightPreview() {
    CsuporkaPreview(darkTheme = false) { NavItemPreviewContent() }
}

@Preview(name = "Nav Item, active and inactive, dark")
@Composable
private fun NavItemDarkPreview() {
    CsuporkaPreview(darkTheme = true) { NavItemPreviewContent() }
}
