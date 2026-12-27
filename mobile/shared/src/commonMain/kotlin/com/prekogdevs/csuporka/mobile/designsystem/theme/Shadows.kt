package com.prekogdevs.csuporka.mobile.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** One Figma effect style: its drop shadows, in Figma's order. */
@Immutable
internal data class CsuporkaShadow(val layers: List<Shadow>)

/**
 * The Figma `Shadow/…` effect styles, with their colors from the current color mode.
 * Blur/Push belongs to the push notification mock-up, which the app does not build.
 */
@Immutable
internal data class CsuporkaShadows(
    /** Shadow/Button */ val button: CsuporkaShadow,
    /** Shadow/Button Honey */ val buttonHoney: CsuporkaShadow,
    /** Shadow/Delete Chip */ val deleteChip: CsuporkaShadow,
    /** Shadow/Sticky */ val sticky: CsuporkaShadow,
    /** Shadow/Sheet */ val sheet: CsuporkaShadow,
    /** Shadow/Dialog */ val dialog: CsuporkaShadow,
    /** Shadow/Toast */ val toast: CsuporkaShadow,
    /** Shadow/Note Card */ val noteCard: CsuporkaShadow,
    /** Shadow/Pot Ring */ val potRing: CsuporkaShadow,
)

private fun shadow(color: Color, x: Int, y: Int, blur: Int, spread: Int) = Shadow(
    radius = blur.dp,
    color = color,
    spread = spread.dp,
    offset = DpOffset(x.dp, y.dp),
)

internal fun csuporkaShadows(colors: CsuporkaColors) = CsuporkaShadows(
    button = CsuporkaShadow(listOf(shadow(colors.buttonShadow, x = 2, y = 3, blur = 0, spread = 0))),
    buttonHoney = CsuporkaShadow(listOf(shadow(colors.honey, x = 2, y = 3, blur = 0, spread = 0))),
    deleteChip = CsuporkaShadow(listOf(shadow(colors.rustContainer, x = 2, y = 3, blur = 0, spread = 0))),
    sticky = CsuporkaShadow(
        listOf(
            shadow(colors.hairline, x = 0, y = 1, blur = 0, spread = 0),
            shadow(colors.shadow, x = 0, y = 8, blur = 14, spread = -10),
        )
    ),
    sheet = CsuporkaShadow(listOf(shadow(colors.shadow, x = 0, y = -10, blur = 30, spread = -12))),
    dialog = CsuporkaShadow(listOf(shadow(colors.shadow, x = 0, y = 20, blur = 40, spread = -16))),
    toast = CsuporkaShadow(listOf(shadow(colors.shadow, x = 0, y = 10, blur = 24, spread = -10))),
    noteCard = CsuporkaShadow(listOf(shadow(colors.shadow, x = 0, y = 10, blur = 20, spread = -12))),
    potRing = CsuporkaShadow(listOf(shadow(colors.background, x = 0, y = 0, blur = 0, spread = 5))),
)

/** Draws [shadow] behind the content, in the outline of [shape]. */
internal fun Modifier.csuporkaShadow(shadow: CsuporkaShadow, shape: Shape): Modifier =
    shadow.layers.fold(this) { modifier, layer -> modifier.dropShadow(shape, layer) }
