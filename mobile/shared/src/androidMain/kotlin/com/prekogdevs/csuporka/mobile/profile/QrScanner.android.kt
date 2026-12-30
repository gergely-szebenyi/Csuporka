package com.prekogdevs.csuporka.mobile.profile

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation

@Composable
internal actual fun rememberCameraAccess(): CameraAccess {
    val context = LocalContext.current
    // Saved, so that turning the phone does not ask again.
    val permission = rememberSaveable {
        mutableStateOf(if (context.mayUseCamera()) CameraPermission.GRANTED else CameraPermission.ASKING)
    }
    var isAsked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        permission.value = if (isGranted) CameraPermission.GRANTED else CameraPermission.DENIED
    }
    LaunchedEffect(launcher) {
        if (permission.value == CameraPermission.ASKING && !isAsked) {
            isAsked = true
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
    // The user may come back from the settings, where they have allowed it.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (context.mayUseCamera()) permission.value = CameraPermission.GRANTED
    }
    return remember(context, permission) { AndroidCameraAccess(context, permission) }
}

private fun Context.mayUseCamera(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private class AndroidCameraAccess(private val context: Context, state: MutableState<CameraPermission>) : CameraAccess {

    override val permission by state

    override fun openSettings() {
        val app = Uri.fromParts("package", context.packageName, null)
        try {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
        } catch (_: ActivityNotFoundException) {
            // A phone without this settings screen: there is nothing else to open.
        }
    }
}

@Composable
internal actual fun QrScanner(onCodeRead: (String) -> Unit, onCameraFailed: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCodeRead by rememberUpdatedState(onCodeRead)
    val currentOnCameraFailed by rememberUpdatedState(onCameraFailed)
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(context, lifecycleOwner) {
        val preview = Preview.Builder().build().apply { setSurfaceProvider { surfaceRequest = it } }
        val analysis = ImageAnalysis.Builder().build()
        val executor = Executors.newSingleThreadExecutor()
        val reader = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build(),
        )
        var provider: ProcessCameraProvider? = null
        try {
            provider = ProcessCameraProvider.awaitInstance(context)
            analysis.setAnalyzer(executor) { image -> reader.read(image) { currentOnCodeRead(it) } }
            provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // CameraX fails in many ways: no back camera, a camera in use, a broken driver.
            currentOnCameraFailed()
        } finally {
            analysis.clearAnalyzer()
            provider?.unbind(preview, analysis)
            executor.shutdown()
            reader.close()
        }
    }
    surfaceRequest?.let { CameraXViewfinder(surfaceRequest = it, modifier = modifier) }
}

/** Looks for a QR code in [image] and closes it, which lets the camera send the next one. */
@OptIn(ExperimentalGetImage::class)
private fun BarcodeScanner.read(image: ImageProxy, onCodeRead: (String) -> Unit) {
    val picture = image.image
    if (picture == null) {
        image.close()
        return
    }
    process(InputImage.fromMediaImage(picture, image.imageInfo.rotationDegrees))
        .addOnSuccessListener { codes -> codes.firstNotNullOfOrNull { it.rawValue }?.let(onCodeRead) }
        .addOnCompleteListener { image.close() }
}
