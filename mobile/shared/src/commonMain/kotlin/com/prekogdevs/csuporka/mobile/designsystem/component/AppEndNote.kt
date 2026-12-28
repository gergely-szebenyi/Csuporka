package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/**
 * The handwritten note at the end of a list (Figma "End Note"), in the faint color. It takes the
 * full width and keeps the Figma margins itself (78 at the start, 16 at the end, 14 above).
 */
@Composable
internal fun AppEndNote(text: String, modifier: Modifier = Modifier) {
    val spacing = CsuporkaTheme.spacing
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = CsuporkaTheme.layout.contentInset, end = spacing.space16, top = spacing.space14),
        style = CsuporkaTheme.typography.handSmall,
        color = CsuporkaTheme.colors.onSurfaceFaint,
    )
}

@Preview(name = "End Note, light")
@Composable
private fun EndNoteLightPreview() {
    CsuporkaPreview(darkTheme = false) { AppEndNote("egy hétre előre lehet tervezni", Modifier.width(393.dp)) }
}

@Preview(name = "End Note, dark")
@Composable
private fun EndNoteDarkPreview() {
    CsuporkaPreview(darkTheme = true) { AppEndNote("egy hétre előre lehet tervezni", Modifier.width(393.dp)) }
}
