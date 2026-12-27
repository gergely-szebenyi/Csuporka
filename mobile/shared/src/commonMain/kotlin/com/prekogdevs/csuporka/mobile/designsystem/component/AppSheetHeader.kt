package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/**
 * The top of a bottom sheet (Figma "Sheet Header"): an optional [date] above the sheet's
 * [title]. Figma draws the handle in this component too; in the app [AppSheet] draws it.
 */
@Composable
internal fun AppSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    date: String? = null,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = spacing.space22),
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
    ) {
        if (date != null) {
            Text(text = date, style = CsuporkaTheme.typography.labelDefault, color = colors.onSurfaceVariant)
        }
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = CsuporkaTheme.typography.displaySheet,
            color = colors.onSurface,
        )
    }
}

@Composable
private fun SheetHeaderSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space24)) {
        AppSheetHeader(title = "Mit főzzünk?", date = "Szerda, december 9.")
        AppSheetHeader(title = "Hány napra?")
    }
}

@Preview(name = "Sheet Header, light")
@Composable
private fun SheetHeaderLightPreview() {
    CsuporkaPreview(darkTheme = false) { SheetHeaderSamples() }
}

@Preview(name = "Sheet Header, dark")
@Composable
private fun SheetHeaderDarkPreview() {
    CsuporkaPreview(darkTheme = true) { SheetHeaderSamples() }
}
