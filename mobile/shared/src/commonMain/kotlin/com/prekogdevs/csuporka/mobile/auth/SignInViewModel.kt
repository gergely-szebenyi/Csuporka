package com.prekogdevs.csuporka.mobile.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * @property running the provider of the running sign-in; `null` when none runs.
 * @property hasFailed whether the last sign-in failed. A cancelled one has not.
 */
internal data class SignInState(val running: SignInProvider? = null, val hasFailed: Boolean = false)

internal sealed interface SignInAction {
    class OnProviderClick(val provider: SignInProvider, val window: SignInWindow) : SignInAction
}

/** After a success there is nothing to do here: the app follows [AuthRepository.session]. */
internal class SignInViewModel(
    private val providers: ProviderSignIn,
    private val auth: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state = _state.asStateFlow()

    fun onAction(action: SignInAction) {
        when (action) {
            is SignInAction.OnProviderClick -> signIn(action.provider, action.window)
        }
    }

    private fun signIn(provider: SignInProvider, window: SignInWindow) {
        if (_state.value.running != null) return
        _state.value = SignInState(running = provider)
        viewModelScope.launch {
            val nonce = createNonce()
            val hasFailed = when (val result = providers.signIn(provider, hashNonce(nonce), window)) {
                is ProviderResult.Token ->
                    auth.signIn(ProviderToken(provider, result.idToken, nonce, result.name)) is Result.Error
                ProviderResult.Cancelled -> false
                ProviderResult.Failed -> true
            }
            _state.value = SignInState(hasFailed = hasFailed)
        }
    }
}
