package com.prekogdevs.csuporka.mobile.auth

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Stands in for the backend: it accepts every token and forgets the session when the app ends.
 * `app-auth-connect` replaces it with the real repository and deletes it.
 */
internal class InMemoryAuthRepository(private val providers: ProviderSignIn) : AuthRepository {

    private val _session = MutableStateFlow(SessionState.SIGNED_OUT)
    override val session = _session.asStateFlow()

    override suspend fun signIn(token: ProviderToken): EmptyResult<DataError> {
        _session.value = SessionState.SIGNED_IN
        return Result.Success(Unit)
    }

    override suspend fun signOut() {
        _session.value = SessionState.SIGNED_OUT
        // The screen that asked for it goes away with the session, and its scope with it.
        withContext(NonCancellable) { providers.forgetAccount() }
    }
}
