package com.prekogdevs.csuporka.mobile.auth

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlinx.coroutines.flow.StateFlow

/** Whether somebody is signed in. */
internal enum class SessionState {
    /** The app has just started and does not know yet. */
    RESTORING,
    SIGNED_OUT,
    SIGNED_IN,
}

/**
 * What a provider gave the app for one sign-in. It is no data class, so that no log can show it.
 *
 * @property nonce the raw nonce; the provider was given its hash.
 * @property name the name Apple gives at the first sign-in only, otherwise `null`. The repository
 *   keeps it until a sign-in succeeds.
 */
internal class ProviderToken(
    val provider: SignInProvider,
    val idToken: String,
    val nonce: String,
    val name: String?,
)

/** The user's session on this device. No function throws; every failure is a [DataError]. */
internal interface AuthRepository {

    val session: StateFlow<SessionState>

    /** Starts a session; on success [session] is [SessionState.SIGNED_IN]. */
    suspend fun signIn(token: ProviderToken): EmptyResult<DataError>

    /** Ends the session on this device at once, whatever else fails. */
    suspend fun signOut()
}
