package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.notifications_wheel_hour
import com.prekogdevs.csuporka.mobile.resources.notifications_wheel_minute
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** The minutes that can be chosen are this far apart. */
internal const val MINUTE_STEP = 5

private const val HOURS = 24
private const val MINUTES = 60 / MINUTE_STEP

/** Figma "Time Wheel": the band is 52 high, 30 from the edges; a column is 84 wide. */
private val BandHeight = 52.dp
private val BandInset = 30.dp
private val ColumnWidth = 84.dp

/** Figma draws rows of 44 and a middle one of 52. Equal rows scroll evenly, and 46 ends as high. */
private val RowHeight = 46.dp

/** Two rows are visible above and below the chosen one. */
internal const val ROWS_BESIDE = 2
private const val VISIBLE_ROWS = 2 * ROWS_BESIDE + 1
private const val FAR_ALPHA = 0.45f

/** The numbers are large already. Beyond this they would not fit their columns and the phone. */
private const val MAX_FONT_SCALE = 1.3f

/** The column repeats its numbers this often in both directions, so that nobody reaches an end. */
private const val TURNS = 1000

/**
 * An hour and a minute to turn (Figma "Time Wheel"). [hour] and [minute] are where the wheel starts;
 * afterwards it only reports. A screen reader meets each column as one value that it can raise and
 * lower.
 */
@Composable
internal fun TimeWheel(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val radius = CsuporkaTheme.radius
    val density = LocalDensity.current
    val shape = RoundedCornerShape(
        topStart = radius.md,
        topEnd = radius.lg,
        bottomEnd = radius.md,
        bottomStart = radius.lgAlt,
    )
    val wheelDensity = remember(density) { Density(density.density, density.fontScale.coerceAtMost(MAX_FONT_SCALE)) }
    CompositionLocalProvider(LocalDensity provides wheelDensity) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BandInset)
                    .height(BandHeight)
                    .background(colors.honeyContainer, shape)
                    .border(CsuporkaTheme.strokes.default, colors.onSurface, shape),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space6),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WheelColumn(
                    label = stringResource(Res.string.notifications_wheel_hour),
                    count = HOURS,
                    step = 1,
                    start = hour,
                    onChange = onHourChange,
                )
                Text(
                    text = ":",
                    modifier = Modifier.clearAndSetSemantics { },
                    style = CsuporkaTheme.typography.displayHero,
                    color = colors.onSurface,
                )
                WheelColumn(
                    label = stringResource(Res.string.notifications_wheel_minute),
                    count = MINUTES,
                    step = MINUTE_STEP,
                    start = minute / MINUTE_STEP,
                    onChange = { onMinuteChange(it * MINUTE_STEP) },
                )
            }
        }
    }
}

/** The numbers 0, [step], … of which there are [count], going round. [start] and [onChange] count steps. */
@Composable
private fun WheelColumn(label: String, count: Int, step: Int, start: Int, onChange: (Int) -> Unit) {
    val list = rememberLazyListState(initialFirstVisibleItemIndex = TURNS * count + start - ROWS_BESIDE)
    val scope = rememberCoroutineScope()
    val reducedMotion = CsuporkaTheme.reducedMotion
    val currentOnChange by rememberUpdatedState(onChange)
    val rowHeightPx = with(LocalDensity.current) { RowHeight.toPx() }
    val chosenRow by remember(list, rowHeightPx) { derivedStateOf { list.middleRow(rowHeightPx) } }
    LaunchedEffect(list, count) {
        snapshotFlow { chosenRow % count }.collect { currentOnChange(it) }
    }
    val chosen = chosenRow % count

    LazyColumn(
        modifier = Modifier
            .width(ColumnWidth)
            .height(RowHeight * VISIBLE_ROWS)
            // A tap on a number brings it to the middle.
            .pointerInput(list, reducedMotion) {
                detectTapGestures { tap ->
                    val top = ((list.firstVisibleItemScrollOffset + tap.y) / rowHeightPx).toInt() +
                        list.firstVisibleItemIndex - ROWS_BESIDE
                    scope.launch { if (reducedMotion) list.scrollToItem(top) else list.animateScrollToItem(top) }
                }
            }
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = (chosen * step).toString()
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = chosen.toFloat(),
                    range = 0f..(count - 1).toFloat(),
                    steps = count - 2,
                )
                setProgress { target ->
                    val row = chosenRow - chosen + target.roundToInt().coerceIn(0, count - 1)
                    scope.launch { list.scrollToItem(row - ROWS_BESIDE) }
                    true
                }
            },
        state = list,
        flingBehavior = rememberSnapFlingBehavior(list),
    ) {
        items(2 * TURNS * count) { row ->
            WheelNumber(text = (row % count * step).toString().padStart(2, '0'), distance = abs(row - chosenRow))
        }
    }
}

/** The row in the middle, or the nearest one while the wheel turns. */
internal fun LazyListState.middleRow(rowHeightPx: Float): Int =
    firstVisibleItemIndex + (firstVisibleItemScrollOffset / rowHeightPx).roundToInt() + ROWS_BESIDE

/** One number. The farther it is from the chosen one, the smaller and paler it is. */
@Composable
private fun WheelNumber(text: String, distance: Int) {
    val typography = CsuporkaTheme.typography
    val colors = CsuporkaTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth().height(RowHeight).alpha(if (distance < ROWS_BESIDE) 1f else FAR_ALPHA),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = when (distance) {
                0 -> typography.displayHero
                1 -> typography.displayDialog
                else -> typography.displaySection
            },
            color = if (distance == 0) colors.onSurface else colors.onSurfaceFaint,
            maxLines = 1,
        )
    }
}

@Composable
private fun TimeWheelPreview(darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        TimeWheel(hour = 10, minute = 0, onHourChange = {}, onMinuteChange = {}, modifier = Modifier.width(393.dp))
    }
}

@Preview(name = "Time Wheel, light")
@Composable
private fun TimeWheelLightPreview() = TimeWheelPreview(darkTheme = false)

@Preview(name = "Time Wheel, dark")
@Composable
private fun TimeWheelDarkPreview() = TimeWheelPreview(darkTheme = true)
