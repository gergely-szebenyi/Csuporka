package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureMetadataOutputObjectsDelegateProtocol
import platform.AVFoundation.AVCaptureOutput
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataMachineReadableCodeObject
import platform.AVFoundation.AVMetadataObjectTypeQRCode
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

@Composable
internal actual fun rememberCameraAccess(): CameraAccess {
    val access = remember { IosCameraAccess() }
    LaunchedEffect(access) { access.ask() }
    return access
}

private class IosCameraAccess : CameraAccess {

    override var permission by mutableStateOf(
        when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> CameraPermission.GRANTED
            AVAuthorizationStatusNotDetermined -> CameraPermission.ASKING
            else -> CameraPermission.DENIED
        },
    )
        private set

    fun ask() {
        if (permission != CameraPermission.ASKING) return
        AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { isGranted ->
            // iOS answers on a thread of its own.
            dispatch_async(dispatch_get_main_queue()) {
                permission = if (isGranted) CameraPermission.GRANTED else CameraPermission.DENIED
            }
        }
    }

    // iOS restarts the app when the user changes the permission there, so nothing has to be read again.
    override fun openSettings() {
        val settings = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(settings, options = emptyMap<Any?, Any>(), completionHandler = null)
    }
}

@Composable
internal actual fun QrScanner(onCodeRead: (String) -> Unit, onCameraFailed: () -> Unit, modifier: Modifier) {
    val currentOnCodeRead by rememberUpdatedState(onCodeRead)
    val currentOnCameraFailed by rememberUpdatedState(onCameraFailed)
    val camera = remember { QrCamera { currentOnCodeRead(it) } }
    LaunchedEffect(camera) {
        if (!camera.start()) currentOnCameraFailed()
    }
    UIKitView(
        factory = { CameraView(camera.session) },
        modifier = modifier,
        onRelease = { camera.stop() },
        // The texts and buttons over the picture belong to the app.
        properties = UIKitInteropProperties(isInteractive = false, isNativeAccessibilityEnabled = false),
    )
}

/** The back camera, which reports the text of each QR code it sees. */
@OptIn(ExperimentalForeignApi::class)
private class QrCamera(private val onCodeRead: (String) -> Unit) :
    NSObject(),
    AVCaptureMetadataOutputObjectsDelegateProtocol {

    val session = AVCaptureSession()

    /** Starting and stopping block their thread, so they do not run on the main one. */
    private val queue = dispatch_queue_create("com.prekogdevs.csuporka.camera", null)

    /** Returns whether there is a camera to start. */
    fun start(): Boolean {
        val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return false
        val input = AVCaptureDeviceInput.deviceInputWithDevice(device, error = null) ?: return false
        val output = AVCaptureMetadataOutput()
        if (!session.canAddInput(input) || !session.canAddOutput(output)) return false
        session.addInput(input)
        session.addOutput(output)
        output.setMetadataObjectsDelegate(this, dispatch_get_main_queue())
        // Known only once the output has its camera.
        output.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
        dispatch_async(queue) { session.startRunning() }
        return true
    }

    fun stop() {
        dispatch_async(queue) { session.stopRunning() }
    }

    override fun captureOutput(
        output: AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection,
    ) {
        didOutputMetadataObjects
            .firstNotNullOfOrNull { (it as? AVMetadataMachineReadableCodeObject)?.stringValue }
            ?.let(onCodeRead)
    }
}

/** Shows the picture of [session], as large as the view and turned with the screen. */
@OptIn(ExperimentalForeignApi::class)
private class CameraView(session: AVCaptureSession) : UIView(CGRectZero.readValue()) {

    private val picture = AVCaptureVideoPreviewLayer(session = session)

    init {
        picture.videoGravity = AVLayerVideoGravityResizeAspectFill
        layer.addSublayer(picture)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        picture.frame = bounds
        val orientation = window?.windowScene?.interfaceOrientation ?: return
        // The two enums have the same numbers for the same way up; 0 is unknown.
        picture.connection?.takeIf { it.supportsVideoOrientation && orientation != 0L }?.videoOrientation = orientation
    }
}
