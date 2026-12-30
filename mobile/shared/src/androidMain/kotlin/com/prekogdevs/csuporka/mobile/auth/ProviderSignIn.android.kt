package com.prekogdevs.csuporka.mobile.auth

import android.app.Activity
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import java.security.MessageDigest
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
internal actual fun rememberSignInWindow(): SignInWindow {
    val activity = LocalActivity.current
    return remember(activity) { SignInWindow(activity) }
}

/** Apple has no SDK for Android; its web flow needs a callback in the backend (D2). */
internal actual val offeredProviders = listOf(SignInProvider.GOOGLE)

internal actual val nativeSignInModule: Module = module {
    single<NativeSignIn> { CredentialManagerSignIn(get()) }
}

/** Google through the system's Credential Manager. The client ID is that of the web client. */
private class CredentialManagerSignIn(context: Context) : NativeSignIn {

    private val credentials = CredentialManager.create(context)

    override suspend fun signIn(
        provider: SignInProvider,
        clientId: String,
        hashedNonce: String,
        window: SignInWindow,
    ): ProviderResult {
        val activity = window.host as? Activity
        if (provider != SignInProvider.GOOGLE || activity == null) return ProviderResult.Failed
        val option = GetSignInWithGoogleOption.Builder(clientId).setNonce(hashedNonce).build()
        return try {
            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            val credential = credentials.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type in GoogleTokenTypes) {
                ProviderResult.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                ProviderResult.Failed
            }
        } catch (_: GetCredentialCancellationException) {
            ProviderResult.Cancelled
        } catch (_: GetCredentialException) {
            ProviderResult.Failed
        } catch (_: GoogleIdTokenParsingException) {
            ProviderResult.Failed
        }
    }

    override suspend fun forgetAccount() {
        try {
            credentials.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: ClearCredentialException) {
            // The user is signed out of the app all the same.
        }
    }
}

private val GoogleTokenTypes = setOf(
    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL,
)

internal actual fun sha256(bytes: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(bytes)
