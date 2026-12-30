package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppIconButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_close
import com.prekogdevs.csuporka.mobile.resources.scanner_body
import com.prekogdevs.csuporka.mobile.resources.scanner_check_failed
import com.prekogdevs.csuporka.mobile.resources.scanner_no_camera
import com.prekogdevs.csuporka.mobile.resources.scanner_not_an_invite
import com.prekogdevs.csuporka.mobile.resources.scanner_permission_body
import com.prekogdevs.csuporka.mobile.resources.scanner_permission_settings
import com.prekogdevs.csuporka.mobile.resources.scanner_permission_title
import com.prekogdevs.csuporka.mobile.resources.scanner_title
import com.prekogdevs.csuporka.mobile.resources.scanner_unknown_invite
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Figma 6.5: the viewfinder's corners, and the texts under them. */
private val ViewfinderSize = 236.dp
private val CornerLength = 50.dp
private val CornerRadius = 16.dp
private val CornerWidth = 6.dp
private val TextTop = 56.dp
private val TextMaxWidth = 480.dp
private const val HINT_ALPHA = 0.85f

/** The camera's picture is dimmed, so that the texts can be read on a bright one too. */
private const val DIM_ALPHA = 0.45f

@Composable
internal fun ScannerRoot(
    onClose: () -> Unit,
    onInviteFound: (InviteCode) -> Unit,
    viewModel: ScannerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val access = rememberCameraAccess()
    var hasCameraFailed by remember { mutableStateOf(false) }
    EventEffect(viewModel.events) { event ->
        when (event) {
            is ScannerEvent.InviteFound -> onInviteFound(event.code)
        }
    }
    ScannerScreen(state.problem, access, hasCameraFailed, onClose) {
        QrScanner(
            onCodeRead = { viewModel.onAction(ScannerAction.OnCodeRead(it)) },
            onCameraFailed = { hasCameraFailed = true },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Reads the QR code of an invite (Figma 6.5). It fills the whole window, dark in both themes.
 * [camera] draws the camera's picture; it is shown only with the permission.
 */
@Composable
internal fun ScannerScreen(
    problem: ScanProblem?,
    access: CameraAccess,
    hasCameraFailed: Boolean,
    onClose: () -> Unit,
    camera: @Composable () -> Unit,
) {
    val colors = CsuporkaTheme.colors
    // Not `safeDrawingPadding`: when the window is recreated, the scanner is first composed inside the
    // tabs' padding, and it would go on leaving out what they have already padded.
    val safeArea = WindowInsets.safeDrawing.asPaddingValues()
    val isScanning = access.permission == CameraPermission.GRANTED && !hasCameraFailed
    Box(Modifier.fillMaxSize().background(colors.onSurfaceFixed)) {
        if (isScanning) {
            camera()
            Box(Modifier.fillMaxSize().background(colors.onSurfaceFixed.copy(alpha = DIM_ALPHA)))
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(safeArea).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            when {
                isScanning -> Aim(problem)
                access.permission == CameraPermission.DENIED -> {
                    Texts(
                        title = stringResource(Res.string.scanner_permission_title),
                        body = stringResource(Res.string.scanner_permission_body),
                    )
                    AppButton(
                        text = stringResource(Res.string.scanner_permission_settings),
                        onClick = access::openSettings,
                        modifier = Modifier.padding(CsuporkaTheme.spacing.space22),
                        variant = ButtonVariant.Honey,
                    )
                }
                hasCameraFailed -> Texts(title = stringResource(Res.string.scanner_no_camera), body = null)
            }
        }
        AppIconButton(
            icon = CsuporkaIcons.close,
            contentDescription = stringResource(Res.string.designsystem_close),
            onClick = onClose,
            modifier = Modifier
                .padding(safeArea)
                .padding(start = CsuporkaTheme.spacing.space12, top = CsuporkaTheme.spacing.space8),
            tint = colors.onPhoto,
        )
    }
}

/** The viewfinder with what to do, or with what was wrong with the last code. */
@Composable
private fun Aim(problem: ScanProblem?) {
    Viewfinder()
    Spacer(Modifier.height(TextTop))
    Texts(
        title = stringResource(Res.string.scanner_title),
        body = stringResource(Res.string.scanner_body).takeIf { problem == null },
    )
    if (problem != null) {
        AppNote(
            text = stringResource(
                when (problem) {
                    ScanProblem.NOT_AN_INVITE -> Res.string.scanner_not_an_invite
                    ScanProblem.UNKNOWN_INVITE -> Res.string.scanner_unknown_invite
                    ScanProblem.CHECK_FAILED -> Res.string.scanner_check_failed
                },
            ),
            modifier = Modifier
                .padding(horizontal = CsuporkaTheme.spacing.space22, vertical = CsuporkaTheme.spacing.space8)
                .widthIn(max = TextMaxWidth)
                .fillMaxWidth()
                // The user looks at the other phone, so a screen reader says it at once.
                .semantics { liveRegion = LiveRegionMode.Polite },
            tone = NoteTone.Rust,
        )
    }
}

@Composable
private fun Texts(title: String, body: String?) {
    val colors = CsuporkaTheme.colors
    Column(
        modifier = Modifier.padding(horizontal = CsuporkaTheme.spacing.space28).widthIn(max = TextMaxWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space4),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = colors.onPhoto,
            style = CsuporkaTheme.typography.displayDialog,
            textAlign = TextAlign.Center,
        )
        if (body != null) {
            Text(
                text = body,
                color = colors.onPhoto.copy(alpha = HINT_ALPHA),
                style = CsuporkaTheme.typography.bodyRegular,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The four honey corners. */
@Composable
private fun Viewfinder() {
    val honey = CsuporkaTheme.colors.honey
    Canvas(Modifier.size(ViewfinderSize)) {
        val edge = CornerWidth.toPx() / 2
        val length = CornerLength.toPx()
        val round = CornerRadius.toPx() * 2
        val corner = Path().apply {
            moveTo(edge, length)
            arcTo(Rect(Offset(edge, edge), Size(round, round)), 180f, 90f, forceMoveTo = false)
            lineTo(length, edge)
        }
        repeat(4) { quarter ->
            rotate(degrees = quarter * 90f) {
                drawPath(corner, honey, style = Stroke(CornerWidth.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun ScannerPreview(permission: CameraPermission, problem: ScanProblem? = null) {
    val access = object : CameraAccess {
        override val permission = permission
        override fun openSettings() = Unit
    }
    CsuporkaPreview(darkTheme = false) {
        Box(Modifier.width(393.dp).height(852.dp)) {
            ScannerScreen(problem, access, hasCameraFailed = false, onClose = {}, camera = {})
        }
    }
}

@Preview(name = "Scanner")
@Composable
private fun ScanningPreview() = ScannerPreview(CameraPermission.GRANTED)

@Preview(name = "Scanner, another QR code")
@Composable
private fun ProblemPreview() = ScannerPreview(CameraPermission.GRANTED, ScanProblem.NOT_AN_INVITE)

@Preview(name = "Scanner, no permission")
@Composable
private fun DeniedPreview() = ScannerPreview(CameraPermission.DENIED)
