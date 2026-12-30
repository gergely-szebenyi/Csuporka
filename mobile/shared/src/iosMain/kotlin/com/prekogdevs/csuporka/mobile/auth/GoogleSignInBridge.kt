package com.prekogdevs.csuporka.mobile.auth

/**
 * Google's SDK for iOS, which is a Swift package that Kotlin cannot call. The app's Swift code
 * implements it and hands it to `initKoin`. Everything runs on the main thread.
 */
interface GoogleSignInBridge {

    /** Opens Google's window and calls exactly one function of [callback]. */
    fun signIn(clientId: String, hashedNonce: String, callback: GoogleSignInCallback)

    fun signOut()
}

interface GoogleSignInCallback {
    fun onToken(idToken: String)
    fun onCancelled()
    fun onFailed()
}
