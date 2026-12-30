@file:OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)

package com.prekogdevs.csuporka.mobile.auth

import androidx.compose.runtime.Composable
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlin.coroutines.resume
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationAppleIDCredential
import platform.AuthenticationServices.ASAuthorizationAppleIDProvider
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationErrorCanceled
import platform.AuthenticationServices.ASAuthorizationScopeEmail
import platform.AuthenticationServices.ASAuthorizationScopeFullName
import platform.AuthenticationServices.ASPresentationAnchor
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.Foundation.NSError
import platform.Foundation.NSPersonNameComponentsFormatter
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.darwin.NSObject

private val window = SignInWindow(host = null)

@Composable
internal actual fun rememberSignInWindow(): SignInWindow = window

internal actual val offeredProviders = listOf(SignInProvider.GOOGLE, SignInProvider.APPLE)

/** `initKoin` on iOS adds the [GoogleSignInBridge]. */
internal actual val nativeSignInModule: Module = module {
    single<NativeSignIn> { IosSignIn(get()) }
}

private class IosSignIn(private val google: GoogleSignInBridge) : NativeSignIn {

    /** The controller holds its delegate weakly, so it is held here while the window is open. */
    private var appleRequest: AppleRequest? = null

    override suspend fun signIn(
        provider: SignInProvider,
        clientId: String,
        hashedNonce: String,
        window: SignInWindow,
    ): ProviderResult = when (provider) {
        SignInProvider.GOOGLE -> suspendCancellableCoroutine { continuation ->
            google.signIn(clientId, hashedNonce, GoogleAnswer(continuation))
        }
        SignInProvider.APPLE -> try {
            suspendCancellableCoroutine { continuation ->
                appleRequest = AppleRequest(continuation).also { it.start(hashedNonce) }
            }
        } finally {
            appleRequest = null
        }
    }

    /** Apple keeps no account in the app. */
    override suspend fun forgetAccount() = google.signOut()
}

private class GoogleAnswer(private val continuation: CancellableContinuation<ProviderResult>) : GoogleSignInCallback {
    override fun onToken(idToken: String) = continuation.resume(ProviderResult.Token(idToken))
    override fun onCancelled() = continuation.resume(ProviderResult.Cancelled)
    override fun onFailed() = continuation.resume(ProviderResult.Failed)
}

private class AppleRequest(private val continuation: CancellableContinuation<ProviderResult>) :
    NSObject(),
    ASAuthorizationControllerDelegateProtocol,
    ASAuthorizationControllerPresentationContextProvidingProtocol {

    private var controller: ASAuthorizationController? = null

    fun start(hashedNonce: String) {
        val request = ASAuthorizationAppleIDProvider().createRequest()
        request.requestedScopes = listOf(ASAuthorizationScopeFullName, ASAuthorizationScopeEmail)
        request.nonce = hashedNonce
        controller = ASAuthorizationController(authorizationRequests = listOf(request)).also {
            it.delegate = this
            it.presentationContextProvider = this
            it.performRequests()
        }
    }

    override fun authorizationController(
        controller: ASAuthorizationController,
        didCompleteWithAuthorization: ASAuthorization,
    ) {
        val credential = didCompleteWithAuthorization.credential as? ASAuthorizationAppleIDCredential
        val token = credential?.identityToken?.let { NSString.create(data = it, encoding = NSUTF8StringEncoding) }
        if (credential == null || token == null) {
            continuation.resume(ProviderResult.Failed)
            return
        }
        val name = credential.fullName?.let { NSPersonNameComponentsFormatter().stringFromPersonNameComponents(it) }
        continuation.resume(ProviderResult.Token(token.toString(), name?.takeIf { it.isNotBlank() }))
    }

    override fun authorizationController(controller: ASAuthorizationController, didCompleteWithError: NSError) {
        val isCancelled = didCompleteWithError.code == ASAuthorizationErrorCanceled
        continuation.resume(if (isCancelled) ProviderResult.Cancelled else ProviderResult.Failed)
    }

    override fun presentationAnchorForAuthorizationController(controller: ASAuthorizationController): ASPresentationAnchor =
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            .let { windows -> windows.firstOrNull { it.isKeyWindow() } ?: windows.firstOrNull() ?: UIWindow() }
}

internal actual fun sha256(bytes: ByteArray): ByteArray {
    val digest = UByteArray(CC_SHA256_DIGEST_LENGTH)
    digest.usePinned { output ->
        if (bytes.isEmpty()) {
            CC_SHA256(null, 0u, output.addressOf(0))
        } else {
            bytes.usePinned { input -> CC_SHA256(input.addressOf(0), bytes.size.toUInt(), output.addressOf(0)) }
        }
    }
    return digest.toByteArray()
}
