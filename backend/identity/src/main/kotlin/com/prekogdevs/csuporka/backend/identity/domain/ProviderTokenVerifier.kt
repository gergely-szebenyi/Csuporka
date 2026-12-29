package com.prekogdevs.csuporka.backend.identity.domain

import com.prekogdevs.csuporka.contract.auth.AuthProvider

/**
 * The person a provider's token was issued for, as the token describes them.
 *
 * @property id the provider's ID of the user.
 * @property name `null` when the token has none; Apple's never has.
 */
data class ProviderUser(val id: String, val name: String?, val email: String?) {
    /** Without the name and email address, so that no log can print them by accident. */
    override fun toString(): String = "ProviderUser(id=$id)"
}

/** Checks the ID token a sign-in provider gave the app. */
fun interface ProviderTokenVerifier {

    /**
     * The user the token was issued for, or `null` when the token is rejected.
     * Throws when the token could not be checked, because the provider's keys are unavailable.
     *
     * @param nonce the raw nonce of this sign-in; the token carries its hash.
     */
    fun verify(provider: AuthProvider, idToken: String, nonce: String): ProviderUser?
}
