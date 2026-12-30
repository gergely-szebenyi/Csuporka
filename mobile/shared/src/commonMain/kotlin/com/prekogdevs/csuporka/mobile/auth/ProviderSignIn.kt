package com.prekogdevs.csuporka.mobile.auth

import androidx.compose.runtime.Composable
import com.prekogdevs.csuporka.mobile.config.Environment
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider

/** How a provider's part of a sign-in ended. */
internal sealed interface ProviderResult {
    /** Not a data class, so that no log can show the token. */
    class Token(val idToken: String, val name: String? = null) : ProviderResult

    /** The user closed the provider's window. */
    data object Cancelled : ProviderResult
    data object Failed : ProviderResult
}

/**
 * The window the provider opens its own over.
 *
 * @property host the activity on Android, `null` on iOS, where the SDKs find the window themselves.
 */
internal class SignInWindow(val host: Any?)

@Composable
internal expect fun rememberSignInWindow(): SignInWindow

/** The providers the sign-in screen offers on this platform, in Figma's order. */
internal expect val offeredProviders: List<SignInProvider>

/** Asks a provider who the user is. No function throws. */
internal interface ProviderSignIn {

    /** Opens the provider's window. The provider puts [hashedNonce] into the token. */
    suspend fun signIn(provider: SignInProvider, hashedNonce: String, window: SignInWindow): ProviderResult

    /** Makes the provider ask for the account again at the next sign-in. */
    suspend fun forgetAccount()
}

/** The platform's SDKs. [clientId] is the app's own ID at the provider. */
internal interface NativeSignIn {

    suspend fun signIn(provider: SignInProvider, clientId: String, hashedNonce: String, window: SignInWindow): ProviderResult

    suspend fun forgetAccount()
}

/**
 * Leads to the platform's SDKs for each provider that has an ID in [clientIds]. For one without, a
 * `local` build signs in with a sample token, so that the app can be tried before the providers are
 * set up; every other build fails. [native] is not created before it is needed.
 */
internal class ConfiguredProviderSignIn(
    private val environment: Environment,
    private val clientIds: Map<SignInProvider, String>,
    native: Lazy<NativeSignIn>,
) : ProviderSignIn {

    private val native by native

    override suspend fun signIn(provider: SignInProvider, hashedNonce: String, window: SignInWindow): ProviderResult {
        val clientId = clientIds[provider].orEmpty()
        return when {
            clientId.isNotEmpty() -> native.signIn(provider, clientId, hashedNonce, window)
            environment == Environment.LOCAL -> ProviderResult.Token("sample-token")
            else -> ProviderResult.Failed
        }
    }

    override suspend fun forgetAccount() {
        if (clientIds.values.any { it.isNotEmpty() }) native.forgetAccount()
    }
}
