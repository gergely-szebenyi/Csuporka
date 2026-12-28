package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Figma "Tag": the icon is 18 and 5 from the label, 7 and 3 of padding (no tokens). */
private val TagIconSize = 18.dp
private val TagGap = 5.dp
private val TagStartPadding = 7.dp
private val TagVerticalPadding = 3.dp

/**
 * A category pill on a recipe's details (Figma "Tag"): a category [icon] and its [label] in an
 * outlined pill. It cannot be tapped.
 */
@Composable
internal fun AppTag(label: String, icon: DrawableResource, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    Row(
        modifier = modifier
            .border(CsuporkaTheme.strokes.line, colors.outline, CircleShape)
            .padding(start = TagStartPadding, end = CsuporkaTheme.spacing.space10)
            .padding(vertical = TagVerticalPadding),
        horizontalArrangement = Arrangement.spacedBy(TagGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = colors.onSurface,
            modifier = Modifier.size(TagIconSize),
        )
        Text(text = label, style = CsuporkaTheme.typography.labelSmall, color = colors.onSurface, maxLines = 1)
    }
}

@Preview(name = "Tag, light")
@Composable
private fun TagLightPreview() {
    CsuporkaPreview(darkTheme = false) { AppTag("Főzelék", CsuporkaIcons.Category.fozelek) }
}

@Preview(name = "Tag, dark")
@Composable
private fun TagDarkPreview() {
    CsuporkaPreview(darkTheme = true) { AppTag("Főzelék", CsuporkaIcons.Category.fozelek) }
}
