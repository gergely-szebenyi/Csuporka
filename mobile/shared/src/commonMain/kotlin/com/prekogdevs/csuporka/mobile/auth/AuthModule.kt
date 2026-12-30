package com.prekogdevs.csuporka.mobile.auth

import com.prekogdevs.csuporka.mobile.config.buildAppleClientId
import com.prekogdevs.csuporka.mobile.config.buildGoogleClientId
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val authModule = module {
    includes(nativeSignInModule)
    single<ProviderSignIn> {
        ConfiguredProviderSignIn(
            environment = get(),
            clientIds = mapOf(
                SignInProvider.GOOGLE to buildGoogleClientId,
                SignInProvider.APPLE to buildAppleClientId,
            ),
            native = inject(),
        )
    }
    single<AuthRepository> { InMemoryAuthRepository(get()) }
    viewModelOf(::SignInViewModel)
}

/** Provides the platform's [NativeSignIn]. */
internal expect val nativeSignInModule: Module
