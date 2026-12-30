package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/** Whether the app may use the camera. */
internal enum class CameraPermission {
    /** The system is asking the user. */
    ASKING,
    GRANTED,
    DENIED,
}

@Stable
internal interface CameraAccess {
    val permission: CameraPermission

    /** Opens the phone's settings of this app, where the user can allow the camera later. */
    fun openSettings()
}

/** The app's access to the camera. It asks for the permission once, when the caller appears without it. */
@Composable
internal expect fun rememberCameraAccess(): CameraAccess

/**
 * The picture of the back camera. It reports the text of a QR code in the picture to [onCodeRead],
 * on the main thread and again and again while it sees the code, and calls [onCameraFailed] when
 * there is no camera to use. It needs [CameraPermission.GRANTED].
 */
@Composable
internal expect fun QrScanner(onCodeRead: (String) -> Unit, onCameraFailed: () -> Unit, modifier: Modifier = Modifier)
