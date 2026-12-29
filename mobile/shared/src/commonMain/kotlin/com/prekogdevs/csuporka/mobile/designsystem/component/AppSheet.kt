package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaShadow
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_close
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The sheet slides up in 250 ms (Figma Alapok, motion). */
internal const val SheetOpenMillis = 250

/** Material 3's standard decelerate easing: the slide slows down towards its end. */
private val SheetOpenEasing = CubicBezierEasing(0f, 0f, 0f, 1f)

/** Decor/Sheet Handle: 56 × 8. */
private val HandleWidth = 56.dp
private val HandleHeight = 8.dp

/** The sheet's width in a wide window (Figma `61:3654`). */
private val SheetCardWidth = 520.dp

/** From this window width a sheet is a card in the middle of the window. */
private val SheetCardFromWidth = 600.dp

/** Whether sheets are cards in this window. */
@Composable
internal fun areSheetsCards(): Boolean = LocalWindowInfo.current.containerDpSize.width >= SheetCardFromWidth

/**
 * A sheet over the screen: from the bottom on a phone, a card in the middle of a wide window. A tap
 * outside and the Android back button close it, and so does dragging the bottom sheet down; each
 * calls [onDismissRequest] (D24). Put an [AppSheetHeader] first in [content].
 */
@Composable
internal fun AppSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (areSheetsCards()) {
        SheetCardDialog(onDismissRequest, modifier, content)
    } else {
        BottomSheet(onDismissRequest, modifier, content)
    }
}

/** The card with its window and scrim. It appears without moving. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetCardDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.fillMaxSize(),
        properties = dialogPropertiesWithoutScrim(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CsuporkaTheme.colors.scrim)
                .pointerInput(Unit) { detectTapGestures { currentOnDismissRequest() } }
                // The keyboard is part of these, so the card stays above it.
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(CsuporkaTheme.spacing.space24),
            contentAlignment = Alignment.Center,
        ) {
            SheetCard(onDismissRequest, modifier, content)
        }
    }
}

/** The card itself, without the window and the scrim. */
@Composable
private fun SheetCard(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(CsuporkaTheme.radius.xl2)
    val windowHeight = LocalWindowInfo.current.containerSize.height.toFloat()
    CompositionLocalProvider(LocalContentColor provides CsuporkaTheme.colors.onSurface) {
        Column(
            modifier = modifier
                .width(SheetCardWidth)
                .csuporkaShadow(CsuporkaTheme.shadows.sheet, shape)
                .clip(shape)
                // Taps on the card must not reach the scrim, which would close it.
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            SheetHandle(
                paperHeight = windowHeight,
                handleModifier = Modifier.semantics {
                    role = Role.Button
                    onClick { onDismissRequest(); true }
                    dismiss { onDismissRequest(); true }
                },
            )
            content()
        }
    }
}

/**
 * The modal bottom sheet (D22): the paper with its grid, the `sheet` radius at the top, Shadow/Sheet
 * and the Figma Sheet Handle. It slides up in 250 ms, at once under reduced motion, and closes like
 * Material 3's.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CsuporkaTheme.colors
    val sheetRadius = CsuporkaTheme.radius.sheet
    val shape = RoundedCornerShape(topStart = sheetRadius, topEnd = sheetRadius)
    val contentMotion = MaterialTheme.motionScheme
    val reducedMotion = CsuporkaTheme.reducedMotion
    val sheetMotion = remember(contentMotion, reducedMotion) {
        SheetMotionScheme(contentMotion, reducedMotion)
    }
    val windowHeight = LocalWindowInfo.current.containerSize.height.toFloat()

    // Material 3 reads the sheet's opening animation from the motion scheme (defaultSpatialSpec).
    MaterialTheme(motionScheme = sheetMotion) {
        // No half-open state: the sheet opens fully, as Figma draws it.
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            // A full-height sheet ends below the status bar.
            modifier = modifier.windowInsetsPadding(WindowInsets.statusBars).sheetShadow(CsuporkaTheme.shadows.sheet, shape, sheetState),
            sheetState = sheetState,
            shape = shape,
            containerColor = colors.background,
            contentColor = colors.onSurface,
            scrimColor = colors.scrim,
            dragHandle = { SheetHandle(paperHeight = windowHeight) },
        ) {
            // The content keeps the app's own motion scheme.
            MaterialTheme(motionScheme = contentMotion) { content() }
        }
    }
}

/**
 * The app's motion scheme with the sheet's 250 ms slide as its default spatial spec. Under
 * reduced motion every spec snaps, so the sheet opens and closes at once.
 */
private class SheetMotionScheme(
    private val base: MotionScheme,
    private val reducedMotion: Boolean,
) : MotionScheme by base {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else tween(SheetOpenMillis, easing = SheetOpenEasing)

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else base.fastSpatialSpec()

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else base.slowSpatialSpec()

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else base.defaultEffectsSpec()

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else base.fastEffectsSpec()

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
        if (reducedMotion) snap() else base.slowEffectsSpec()
}

/**
 * Draws [shadow] behind the sheet. Material 3 moves the sheet inside the node this modifier sits
 * on, so the shadow follows the sheet's offset, read in the draw phase.
 */
@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.sheetShadow(shadow: CsuporkaShadow, shape: Shape, state: SheetState): Modifier =
    shadow.layers.fold(this) { modifier, layer ->
        modifier.dropShadow(shape) {
            val sheetOffset = runCatching { state.requireOffset() }.getOrNull()
            if (sheetOffset == null) {
                alpha = 0f
            } else {
                radius = layer.radius.toPx()
                spread = layer.spread.toPx()
                color = layer.color
                offset = Offset(layer.offset.x.toPx(), layer.offset.y.toPx() + sheetOffset)
            }
        }
    }

/**
 * Decor/Sheet Handle. On a bottom sheet it is in Material 3's drag handle slot, which closes the
 * sheet when activated; the card passes the same as [handleModifier].
 * It also draws the paper of the whole sheet, [paperHeight] pixels down from the sheet's top,
 * because the slot is the first thing inside the sheet; the sheet's shape clips it.
 */
@Composable
private fun SheetHandle(paperHeight: Float, handleModifier: Modifier = Modifier) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val closeLabel = stringResource(Res.string.designsystem_close)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind { drawPaper(colors.background, colors.backgroundGrid, height = paperHeight) }
            // Figma: the sheet's top padding, then the handle's own 6 and the header's gap of 2.
            .padding(top = spacing.space10, bottom = spacing.space6 + spacing.space2),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(CsuporkaIcons.Decor.sheetHandle),
            contentDescription = null,
            modifier = Modifier
                .size(HandleWidth, HandleHeight)
                .then(handleModifier)
                .semantics { contentDescription = closeLabel },
        )
    }
}

/** The sheet as it looks open, without the window, for the previews. */
@Composable
private fun SheetPreviewFrame() {
    val sheetRadius = CsuporkaTheme.radius.sheet
    val shape = RoundedCornerShape(topStart = sheetRadius, topEnd = sheetRadius)
    Column(Modifier.width(393.dp).clip(shape)) {
        SheetHandle(paperHeight = 2000f)
        AppSheetHeader(title = "Mit főzzünk?", date = "Szerda, december 9.")
        Box(Modifier.size(393.dp, 120.dp))
    }
}

@Preview(name = "Sheet, light")
@Composable
private fun SheetLightPreview() {
    CsuporkaPreview(darkTheme = false) { SheetPreviewFrame() }
}

@Preview(name = "Sheet, dark")
@Composable
private fun SheetDarkPreview() {
    CsuporkaPreview(darkTheme = true) { SheetPreviewFrame() }
}

@Composable
private fun SheetCardSample() {
    SheetCard(onDismissRequest = {}) {
        AppSheetHeader(title = "Mit főzzünk?", date = "Szerda, december 9.")
        Box(Modifier.size(393.dp, 120.dp))
    }
}

@Preview(name = "Sheet as a card, light")
@Composable
private fun SheetCardLightPreview() {
    CsuporkaPreview(darkTheme = false) { SheetCardSample() }
}

@Preview(name = "Sheet as a card, dark")
@Composable
private fun SheetCardDarkPreview() {
    CsuporkaPreview(darkTheme = true) { SheetCardSample() }
}
