package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalSizeVariant
import com.prekogdevs.csuporka.mobile.designsystem.theme.SizeVariant
import org.jetbrains.compose.resources.painterResource

/**
 * The sizes of Figma's "Nav Pot Item" (no tokens): the room the pot takes in the item's column,
 * the circle, and how far the circle rises above that room, which is above the bar.
 */
private class PotSize(val roomWidth: Dp, val roomHeight: Dp, val circle: Dp, val ring: Boolean)

/** Size=Large: a 62 circle raised 34 above the bar, in a 62 by 28 room. */
private val LargePot = PotSize(roomWidth = 62.dp, roomHeight = 28.dp, circle = 62.dp, ring = true)

/** Size=Small: a 56 circle raised 30 above the bar, in a 56 by 26 room. */
private val SmallPot = PotSize(roomWidth = 56.dp, roomHeight = 26.dp, circle = 56.dp, ring = true)

/** Size=Rail: a 62 circle inside its room, without the ring. */
private val RailPot = PotSize(roomWidth = 62.dp, roomHeight = 62.dp, circle = 62.dp, ring = false)

private val PotLogoSize = 34.dp

/** How far the ring reaches around the circle. */
private val PotRingWidth = 5.dp

private fun Modifier.ring(color: Color): Modifier =
    drawBehind { drawCircle(color, radius = size.minDimension / 2 + PotRingWidth.toPx()) }

/**
 * The Tervező tab (Figma "Nav Pot Item"): the pot logo in a dark circle above the [label].
 * In the bar the circle rises above the bar's top line, with a ring in the background color around it (Figma's
 * Large and Small sizes, by `CsuporkaTheme.sizeVariant`); in the rail it sits inside the item.
 * Selected and unselected differ only in the label's color and the underline, as in [AppNavItem].
 *
 * A tap on the raised part of the circle selects the tab too. Screen readers announce only the
 * [label], as a tab.
 */
@Composable
internal fun AppNavPotItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placement: NavPlacement = NavPlacement.Bar,
) {
    val size = when {
        placement == NavPlacement.Rail -> RailPot
        CsuporkaTheme.sizeVariant == SizeVariant.Small -> SmallPot
        else -> LargePot
    }
    val interactionSource = remember { MutableInteractionSource() }
    NavItemColumn(selected, onClick, placement, modifier, interactionSource, indication = null) {
        Box(Modifier.size(size.roomWidth, size.roomHeight)) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .wrapContentSize(Alignment.BottomCenter, unbounded = true)
                    .size(size.circle)
                    .then(
                        if (size.ring) {
                            Modifier.ring(CsuporkaTheme.colors.background)
                        } else {
                            Modifier
                        }
                    )
                    .background(CsuporkaTheme.colors.potContainer, CircleShape)
                    // The circle is drawn outside the item's column where it rises above the bar,
                    // and that part takes taps for the tab. The column carries the tab's semantics.
                    .clearAndSetSemantics {}
                    // A press anywhere on the item shows on the circle.
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(
                            bounded = false,
                            radius = size.circle / 2,
                            color = CsuporkaTheme.colors.onPotContainer,
                        ),
                        onClick = onClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(CsuporkaIcons.logoPot),
                    contentDescription = null,
                    modifier = Modifier.size(PotLogoSize),
                )
            }
        }
        NavLabelAndUnderline(label, selected)
    }
}

@Composable
private fun NavPotItemPreviewContent(placement: NavPlacement) {
    Row(
        modifier = Modifier.padding(top = CsuporkaTheme.spacing.space40),
        horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24),
    ) {
        AppNavPotItem("Tervező", selected = true, onClick = {}, Modifier.width(90.dp), placement)
        AppNavPotItem("Tervező", selected = false, onClick = {}, Modifier.width(90.dp), placement)
    }
}

@Preview(name = "Nav Pot Item, Large, light")
@Composable
private fun NavPotItemLargeLightPreview() {
    CsuporkaPreview(darkTheme = false) { NavPotItemPreviewContent(NavPlacement.Bar) }
}

@Preview(name = "Nav Pot Item, Large, dark")
@Composable
private fun NavPotItemLargeDarkPreview() {
    CsuporkaPreview(darkTheme = true) { NavPotItemPreviewContent(NavPlacement.Bar) }
}

@Preview(name = "Nav Pot Item, Small, light")
@Composable
private fun NavPotItemSmallLightPreview() {
    CsuporkaPreview(darkTheme = false) {
        CompositionLocalProvider(LocalSizeVariant provides SizeVariant.Small) {
            NavPotItemPreviewContent(NavPlacement.Bar)
        }
    }
}

@Preview(name = "Nav Pot Item, Small, dark")
@Composable
private fun NavPotItemSmallDarkPreview() {
    CsuporkaPreview(darkTheme = true) {
        CompositionLocalProvider(LocalSizeVariant provides SizeVariant.Small) {
            NavPotItemPreviewContent(NavPlacement.Bar)
        }
    }
}

@Preview(name = "Nav Pot Item, Rail, light")
@Composable
private fun NavPotItemRailLightPreview() {
    CsuporkaPreview(darkTheme = false) { NavPotItemPreviewContent(NavPlacement.Rail) }
}

@Preview(name = "Nav Pot Item, Rail, dark")
@Composable
private fun NavPotItemRailDarkPreview() {
    CsuporkaPreview(darkTheme = true) { NavPotItemPreviewContent(NavPlacement.Rail) }
}
