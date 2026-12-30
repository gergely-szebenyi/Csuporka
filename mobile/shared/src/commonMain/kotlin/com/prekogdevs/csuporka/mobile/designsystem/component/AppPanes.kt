package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** The two columns of Figma `60:5094` and the least room that both need. */
private const val FirstPaneWidth = 370f
private const val SecondPaneWidth = 342f
private val PanesFromWidth = 680.dp

private val DashLength = 6.dp
private val DashGap = 4.dp

/** Whether two screens fit beside each other in [width]. A larger text needs more room. */
internal fun hasRoomForPanes(width: Dp, fontScale: Float): Boolean = width / fontScale >= PanesFromWidth

/**
 * One screen, or two beside each other with a dashed line between them. [first] stays the same
 * composition when [second] comes and goes, so it keeps its place.
 */
@Composable
internal fun AppPanes(
    second: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
) {
    val line = CsuporkaTheme.colors.outline
    val lineWidth = CsuporkaTheme.strokes.line
    Row(modifier.fillMaxSize()) {
        Box(Modifier.weight(FirstPaneWidth).fillMaxHeight()) { first() }
        if (second != null) {
            Box(
                Modifier.weight(SecondPaneWidth).fillMaxHeight().drawBehind {
                    drawLine(
                        color = line,
                        start = Offset(lineWidth.toPx() / 2, 0f),
                        end = Offset(lineWidth.toPx() / 2, size.height),
                        strokeWidth = lineWidth.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(DashLength.toPx(), DashGap.toPx())),
                    )
                },
            ) { second() }
        }
    }
}

@Composable
private fun PanesSample() {
    AppPanes(
        second = { AppPage(topBar = { AppBackTopBar(onBackClick = {}) }) { AppPageTitle(title = "Bableves") } },
        modifier = Modifier.width(712.dp).height(300.dp),
    ) {
        AppPage(topBar = { AppBackTopBar(onBackClick = {}) }) { AppPageTitle(title = "Receptek") }
    }
}

@Preview(name = "Panes, light")
@Composable
private fun PanesLightPreview() {
    CsuporkaPreview(darkTheme = false) { PanesSample() }
}

@Preview(name = "Panes, dark")
@Composable
private fun PanesDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PanesSample() }
}
