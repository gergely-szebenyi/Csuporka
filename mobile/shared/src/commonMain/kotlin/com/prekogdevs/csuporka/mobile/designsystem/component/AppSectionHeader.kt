package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/**
 * A section heading inside a screen (Figma "Section Header"): the [title] on the content line, with
 * an optional muted [count] on the same baseline. It takes the full width and keeps the Figma
 * margins itself (78 at the start, 20 at the end, 20 above, 6 below).
 */
@Composable
internal fun AppSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: String? = null,
) {
    val spacing = CsuporkaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = CsuporkaTheme.layout.contentInset,
                end = spacing.space20,
                top = spacing.space20,
                bottom = spacing.space6,
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing.space10),
    ) {
        Text(
            text = title,
            modifier = Modifier
                .weight(1f, fill = false)
                .alignByBaseline()
                .semantics { heading() },
            style = CsuporkaTheme.typography.displaySection,
            color = CsuporkaTheme.colors.onSurface,
        )
        if (count != null) {
            Text(
                text = count,
                modifier = Modifier.alignByBaseline(),
                style = CsuporkaTheme.typography.bodyCaption,
                color = CsuporkaTheme.colors.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionHeaderSamples() {
    Column(Modifier.width(393.dp)) {
        AppSectionHeader(title = "Teszt család")
        AppSectionHeader(title = "Teszt család", count = "3 tag")
    }
}

@Preview(name = "Section Header, light")
@Composable
private fun SectionHeaderLightPreview() {
    CsuporkaPreview(darkTheme = false) { SectionHeaderSamples() }
}

@Preview(name = "Section Header, dark")
@Composable
private fun SectionHeaderDarkPreview() {
    CsuporkaPreview(darkTheme = true) { SectionHeaderSamples() }
}
