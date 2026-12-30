package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** Figma "Group Header": at least 28 high, the days 11 from the end of their column (no tokens). */
private val GroupHeaderMinHeight = 28.dp
private val GroupHeaderDaysEndPadding = 11.dp

/**
 * A shopping list group's header (Figma "Group Header"): the [days] in the column on the left,
 * right-aligned, and the [title] beside them, on one baseline. Days that do not fit the margin
 * wrap. Screen readers read [daysDescription] instead of the short days. It takes the full width
 * and leaves 16 points free at its end (D35).
 */
@Composable
internal fun AppGroupHeader(
    days: String,
    title: String,
    modifier: Modifier = Modifier,
    daysDescription: String = days,
) {
    val layout = CsuporkaTheme.layout
    val spacing = CsuporkaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = spacing.space16)
            .heightIn(min = GroupHeaderMinHeight),
    ) {
        Text(
            text = days,
            modifier = Modifier
                .width(layout.marginColumn)
                .padding(end = GroupHeaderDaysEndPadding)
                .alignByBaseline()
                .clearAndSetSemantics { contentDescription = daysDescription },
            style = CsuporkaTheme.typography.labelSmall,
            color = CsuporkaTheme.colors.honeyText,
            textAlign = TextAlign.End,
        )
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(start = spacing.space14)
                .alignByBaseline()
                .semantics { heading() },
            style = CsuporkaTheme.typography.displaySection,
            color = CsuporkaTheme.colors.onSurface,
        )
    }
}

@Composable
private fun GroupHeaderSamples() {
    Column(Modifier.width(393.dp)) {
        AppGroupHeader(days = "Szo", title = "Lencsefőzelék fasírttal")
        AppGroupHeader(days = "H, Sze, P, V", title = "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta")
    }
}

@Preview(name = "Group Header, light")
@Composable
private fun GroupHeaderLightPreview() {
    CsuporkaPreview(darkTheme = false) { GroupHeaderSamples() }
}

@Preview(name = "Group Header, dark")
@Composable
private fun GroupHeaderDarkPreview() {
    CsuporkaPreview(darkTheme = true) { GroupHeaderSamples() }
}
