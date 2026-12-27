package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/**
 * The red notebook margin line (Figma "Margin Line"). It fills the height it is given; the
 * screen places it `CsuporkaTheme.layout.marginLine` from the start edge, from the page title
 * to the bottom of the sheet.
 */
@Composable
internal fun AppMarginLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(CsuporkaTheme.strokes.line)
            .background(CsuporkaTheme.colors.marginLine),
    )
}

@Preview(name = "Margin Line, light")
@Composable
private fun MarginLineLightPreview() {
    CsuporkaPreview(darkTheme = false) { AppMarginLine(Modifier.height(200.dp)) }
}

@Preview(name = "Margin Line, dark")
@Composable
private fun MarginLineDarkPreview() {
    CsuporkaPreview(darkTheme = true) { AppMarginLine(Modifier.height(200.dp)) }
}
