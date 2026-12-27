package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** The squared paper's grid: a line every 18 points, 1 point wide (Figma "Paper Background", Grid). */
private val GridStep = 18.dp
private val GridLine = 1.dp

/**
 * Squared notebook paper: the paper color with the grid on top, behind [content]. Both colors
 * follow light and dark (Figma "Paper Background"). It fills what [modifier] gives it.
 */
@Composable
internal fun AppPaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val paper = CsuporkaTheme.colors.background
    val grid = CsuporkaTheme.colors.backgroundGrid
    Box(modifier = modifier.drawBehind { drawPaper(paper, grid) }, content = content)
}

/**
 * Draws the paper from the top left corner, [height] pixels down. The sheet passes a height larger
 * than the node it draws from, to fill the whole sheet below it.
 */
internal fun DrawScope.drawPaper(paper: Color, grid: Color, height: Float = size.height) {
    drawRect(paper, size = Size(size.width, height))
    val step = GridStep.toPx()
    val line = GridLine.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(grid, topLeft = Offset(x, 0f), size = Size(line, height))
        x += step
    }
    var y = 0f
    while (y < height) {
        drawRect(grid, topLeft = Offset(0f, y), size = Size(size.width, line))
        y += step
    }
}

@Preview(name = "Paper Background, light")
@Composable
private fun PaperBackgroundLightPreview() {
    CsuporkaPreview(darkTheme = false) { AppPaperBackground(Modifier.size(200.dp, 300.dp)) }
}

@Preview(name = "Paper Background, dark")
@Composable
private fun PaperBackgroundDarkPreview() {
    CsuporkaPreview(darkTheme = true) { AppPaperBackground(Modifier.size(200.dp, 300.dp)) }
}
