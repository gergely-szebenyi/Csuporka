package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonSize
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipe_link
import com.prekogdevs.csuporka.mobile.resources.recipe_link_open
import org.jetbrains.compose.resources.stringResource

/** Figma "Link Card": tilted by 1 degree, 8 around it, and corners of 4 and 6 without a token. */
private const val CardRotation = -1f
private val TopStartCorner = 4.dp
private val TopEndCorner = 16.dp
private val BottomEndCorner = 6.dp

/**
 * A link of a recipe's description (Figma "Link Card"): a slip of paper with the [label] of the
 * link and the button that opens it. The paper is light in both color modes. It takes the width it
 * is given and keeps Figma's 8 around it for the tilt.
 */
@Composable
internal fun LinkCard(label: String, onOpenClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val shape = RoundedCornerShape(
        topStart = TopStartCorner,
        topEnd = TopEndCorner,
        bottomEnd = BottomEndCorner,
        bottomStart = CsuporkaTheme.radius.md,
    )
    Column(
        modifier = modifier
            .padding(spacing.space8)
            .rotate(CardRotation)
            .csuporkaShadow(CsuporkaTheme.shadows.noteCard, shape)
            .background(colors.qrBackground, shape)
            .fillMaxWidth()
            .padding(start = spacing.space16, top = spacing.space16, end = spacing.space16, bottom = spacing.space14),
    ) {
        Text(
            text = stringResource(Res.string.recipe_link),
            style = CsuporkaTheme.typography.labelSmall,
            color = colors.onSurfaceVariantFixed,
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = spacing.space4, bottom = spacing.space12),
            style = CsuporkaTheme.typography.bodyStrongSmall,
            color = colors.onSurfaceFixed,
        )
        AppButton(
            text = stringResource(Res.string.recipe_link_open),
            onClick = onOpenClick,
            variant = ButtonVariant.Honey,
            size = ButtonSize.Small,
            icon = CsuporkaIcons.ext,
        )
    }
}

@Composable
private fun LinkCardSamples() {
    Column(Modifier.width(315.dp)) {
        LinkCard(label = "streetkitchen.hu/rantott-hal", onOpenClick = {})
        LinkCard(label = "www.example.com/egy/nagyon/hosszu/cim/ami/nem/fer/ki/egy/sorba", onOpenClick = {})
    }
}

@Preview(name = "Link Card, light")
@Composable
private fun LinkCardLightPreview() {
    CsuporkaPreview(darkTheme = false) { LinkCardSamples() }
}

@Preview(name = "Link Card, dark")
@Composable
private fun LinkCardDarkPreview() {
    CsuporkaPreview(darkTheme = true) { LinkCardSamples() }
}
