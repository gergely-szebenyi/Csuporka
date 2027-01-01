package com.prekogdevs.csuporka.mobile.auth

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.EmptyResult
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow

/** Answers with [result]. While [hold] is set, each call waits for it. */
internal class FakeProviderSignIn : ProviderSignIn, NativeSignIn {

    var result: ProviderResult = ProviderResult.Token("id-token", "Teszt Elek")
    var hold: CompletableDeferred<Unit>? = null

    val asked = mutableListOf<SignInProvider>()
    val nonces = mutableListOf<String>()
    val clientIds = mutableListOf<String>()
    val windows = mutableListOf<SignInWindow>()
    var forgotten = 0
        private set

    override suspend fun signIn(provider: SignInProvider, hashedNonce: String, window: SignInWindow): ProviderResult {
        asked += provider
        nonces += hashedNonce
        windows += window
        hold?.await()
        return result
    }

    override suspend fun signIn(
        provider: SignInProvider,
        clientId: String,
        hashedNonce: String,
        window: SignInWindow,
    ): ProviderResult {
        clientIds += clientId
        return signIn(provider, hashedNonce, window)
    }

    override suspend fun forgetAccount() {
        hold?.await()
        forgotten++
    }
}

/** Its session is whatever the test sets; [answer] is the result of every sign-in. While [hold] is set, each call waits for it. */
internal class FakeAuthRepository(state: SessionState = SessionState.SIGNED_IN) : AuthRepository {

    override val session = MutableStateFlow(state)
    var answer: EmptyResult<DataError> = Result.Success(Unit)
    var hold: CompletableDeferred<Unit>? = null
    val tokens = mutableListOf<ProviderToken>()

    override suspend fun signIn(token: ProviderToken): EmptyResult<DataError> {
        tokens += token
        hold?.await()
        if (answer is Result.Success) session.value = SessionState.SIGNED_IN
        return answer
    }

    override suspend fun signOut() {
        session.value = SessionState.SIGNED_OUT
        hold?.await()
    }
}

internal val testWindow = SignInWindow(host = null)
