package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider

/** Checks the ID token a sign-in provider gave the app. */
fun interface ProviderTokenVerifier {

    /**
     * The provider's ID of the user the token was issued for, or `null` when the token is rejected.
     * Throws when the token could not be checked, because the provider's keys are unavailable.
     *
     * @param nonce the raw nonce of this sign-in; the token carries its hash.
     */
    fun verify(provider: AuthProvider, idToken: String, nonce: String): String?
}
