package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import kotlin.math.PI
import kotlin.math.cos

/** Figma "Loading": 120 above the picture, 12 between picture and caption (no tokens). */
private val LoadingTopPadding = 120.dp
private val LoadingGap = 12.dp
private val LoadingIllustrationSize = 120.dp

/**
 * The moving honey's wave, in the 120-unit viewport of Illustration/Pot Fill (D25): one wave is as
 * long as the honey is wide (19 to 101), 5 high on each side of the drawn level's middle, and
 * runs its own length from left to right in 1.5 seconds.
 */
private const val WaveLength = 82f
private const val WaveAmplitude = 5f
private const val WaveLevel = 79f
private const val WaveRoundMillis = 1_500

/**
 * The loading state (Figma "Loading"): the half-full pot and the feature's [caption], centered
 * in the room after [startInset]. A wave runs along the honey's top from left to right; under reduced
 * motion the honey is still, as Figma draws it (D25). Screen readers read only the caption.
 */
@Composable
internal fun AppLoading(
    caption: String,
    modifier: Modifier = Modifier,
    startInset: Dp = CsuporkaTheme.layout.marginColumn,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = startInset,
                end = CsuporkaTheme.layout.screenEdge,
                top = LoadingTopPadding,
            )
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(LoadingGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoadingPot(Modifier.size(LoadingIllustrationSize))
        Text(
            text = caption,
            style = CsuporkaTheme.typography.labelChip,
            color = CsuporkaTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** The Loading pot with its moving honey (D25); it takes the size it is given. */
@Composable
internal fun LoadingPot(modifier: Modifier = Modifier) {
    if (CsuporkaTheme.reducedMotion) {
        PotFill(wavePhase = null, modifier = modifier)
    } else {
        val phase = rememberInfiniteTransition(label = "honey").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = WaveRoundMillis, easing = LinearEasing)),
            label = "wavePhase",
        )
        PotFill(wavePhase = phase, modifier = modifier)
    }
}

/**
 * Illustration/Pot Fill, drawn from the path data of `illustration_pot_fill.xml` so that the honey
 * can move. With a [wavePhase] (0 to 1, one wave length), the honey is the moving wave, clipped to
 * the pot; without one, it is the honey as Figma draws it. The colors are the tokens the Figma
 * illustration is bound to, so it follows the theme.
 */
@Composable
private fun PotFill(wavePhase: State<Float>?, modifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val paths = remember { PotFillPaths() }
    Canvas(modifier) {
        val unit = size.width / PotFillViewport
        scale(unit, unit, pivot = Offset.Zero) {
            val stroke = Stroke(width = PotFillStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(paths.inside, colors.surface)
            clipPath(paths.inside) {
                if (wavePhase == null) {
                    drawPath(paths.honey, colors.honey)
                } else {
                    translate(left = wavePhase.value * WaveLength) { drawPath(paths.wave, colors.honey) }
                }
            }
            drawPath(paths.outline, colors.onSurface, style = stroke)
            drawPath(paths.lid, colors.potLid)
            drawPath(paths.lid, colors.onSurface, style = stroke)
        }
    }
}

private const val PotFillViewport = 120f
private const val PotFillStrokeWidth = 2.2f

/** The four paths of `illustration_pot_fill.xml`, in the order they are drawn. */
private class PotFillPaths {
    val inside: Path = path("M30,52C21,61 18,72 18,83C18,104 36,113 60,113C84,113 102,104 102,83C102,72 99,61 90,52H30Z")
    val honey: Path = path("M19,80C34,75 44,85 60,80C76,75 86,75 101,80C101.6,81 101.9,82 102,83C102,104 84,113 60,113C36,113 18,104 18,83C18,82 18.3,81 19,80Z")
    val outline: Path = path("M30,52C21,61 18,72 18,83C18,104 36,113 60,113C84,113 102,104 102,83C102,72 99,61 90,52")
    val lid: Path = path("M28,40.6C49,39.2 71,39.1 92,40.8C92.6,44.8 92.5,48.8 92.1,53C70.8,54.2 49.5,54.2 28.1,52.9C27.5,48.8 27.5,44.8 28,40.6Z")

    /**
     * The moving honey at phase 0: a sine wave whose low point (the largest y) is at x 60, filled
     * down past the pot's bottom. It reaches one wave length left of the pot, so it still covers
     * the pot when shifted right by up to one wave length.
     */
    val wave: Path = Path().apply {
        val left = 18f - WaveLength - 2f
        val right = 102f + 2f
        moveTo(left, PotFillViewport)
        var x = left
        while (x <= right) {
            lineTo(x, WaveLevel + WaveAmplitude * cos(2 * PI.toFloat() * (x - 60f) / WaveLength))
            x += 1f
        }
        lineTo(right, PotFillViewport)
        close()
    }

    private fun path(data: String): Path = PathParser().parsePathString(data).toPath()
}

@Preview(name = "Loading, light", widthDp = 393)
@Composable
private fun LoadingLightPreview() {
    CsuporkaPreview(darkTheme = false) { AppLoading(caption = "Betöltjük a hetet…") }
}

@Preview(name = "Loading, dark", widthDp = 393)
@Composable
private fun LoadingDarkPreview() {
    CsuporkaPreview(darkTheme = true) { AppLoading(caption = "Betöltjük a hetet…") }
}
