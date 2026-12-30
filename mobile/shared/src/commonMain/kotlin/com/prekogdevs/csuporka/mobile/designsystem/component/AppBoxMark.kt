package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme

/** The Figma Box Mark states: not done and done. */
internal enum class BoxMarkState { Empty, Checked }

/** Figma "Box Mark": 24 by default, strokes 1.7 and 2.2 for the check; they keep their width when resized. */
private val BoxMarkSize = 24.dp
private val BoxMarkStroke = 1.7.dp
private val BoxMarkCheckStroke = 2.2.dp
private const val BoxMarkViewport = 24f
private const val CheckDrawMillis = 180

/**
 * The hand-drawn checkbox mark (Figma "Box Mark"), drawn from the path data of the `box_mark_*.xml`
 * files in [color], ink by default. When it turns [BoxMarkState.Checked] while shown, the check
 * draws itself in 180 ms; it appears finished when the mark is first shown checked, and at once
 * under reduced motion (D37). Unchecking removes it at once. It is a picture only: the row around
 * it carries the state for screen readers.
 */
@Composable
internal fun AppBoxMark(
    state: BoxMarkState,
    modifier: Modifier = Modifier,
    color: Color = CsuporkaTheme.colors.onSurface,
) {
    val checked = state == BoxMarkState.Checked
    val drawsCheck = checked && !CsuporkaTheme.reducedMotion
    val check = animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (drawsCheck) tween(durationMillis = CheckDrawMillis) else snap(),
        label = "check",
    )
    Box(modifier.size(BoxMarkSize).boxMark(color, check))
}

private fun Modifier.boxMark(color: Color, check: State<Float>): Modifier =
    drawWithCache {
        val scale = Matrix().apply { scale(size.width / BoxMarkViewport, size.height / BoxMarkViewport) }
        val outline = scaled(BoxMarkPaths.box, scale)
        val tick = scaled(BoxMarkPaths.check, scale)
        val tickMeasure = PathMeasure().apply { setPath(tick, forceClosed = false) }
        val tickPart = Path()
        val stroke = Stroke(width = BoxMarkStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val checkStroke = Stroke(width = BoxMarkCheckStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        onDrawBehind {
            drawPath(outline, color, style = stroke)
            val drawn = check.value
            if (drawn > 0f) {
                tickPart.reset()
                tickMeasure.getSegment(0f, tickMeasure.length * drawn, tickPart, startWithMoveTo = true)
                drawPath(tickPart, color, style = checkStroke)
            }
        }
    }

private fun scaled(source: Path, matrix: Matrix): Path = Path().apply {
    addPath(source)
    transform(matrix)
}

/** The paths of `box_mark_empty.xml` and `box_mark_checked.xml`, in 24 units. */
private object BoxMarkPaths {
    val box: Path = path("M4.2,4.9C9.4,4.4 14.6,4.5 19.6,4.8C20.1,9.8 20,14.6 19.7,19.6C14.6,20 9.5,20 4.4,19.7C4,14.8 3.9,9.8 4.2,4.9Z")
    val check: Path = path("M7.6,12.3C9.2,13.7 10.2,15.1 11.1,16.7C13.4,12 16.5,8.1 20.7,4.5")

    private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
}

@Composable
private fun BoxMarkSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space16)) {
        AppBoxMark(BoxMarkState.Empty)
        AppBoxMark(BoxMarkState.Checked)
        AppBoxMark(BoxMarkState.Checked, Modifier.size(20.dp))
    }
}

@Preview(name = "Box Mark, light")
@Composable
private fun BoxMarkLightPreview() {
    CsuporkaPreview(darkTheme = false) { BoxMarkSamples() }
}

@Preview(name = "Box Mark, dark")
@Composable
private fun BoxMarkDarkPreview() {
    CsuporkaPreview(darkTheme = true) { BoxMarkSamples() }
}
