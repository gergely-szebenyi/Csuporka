package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.auth.GoogleSignInBridge
import org.koin.dsl.module

/** Starts Koin on iOS, with the Swift part of the sign-in. `iOSApp` calls it once. */
fun initKoin(googleSignIn: GoogleSignInBridge) = initKoin {
    modules(module { single<GoogleSignInBridge> { googleSignIn } })
}
