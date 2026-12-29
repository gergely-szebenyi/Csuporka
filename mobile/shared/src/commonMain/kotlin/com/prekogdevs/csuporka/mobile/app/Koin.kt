package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.config.configModule
import com.prekogdevs.csuporka.mobile.network.networkModule
import com.prekogdevs.csuporka.mobile.recipes.recipesModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Every Koin module of the app. */
val appModules = listOf(
    configModule,
    networkModule,
    recipesModule,
)

/**
 * Starts Koin with [appModules]. Each platform calls it exactly once at startup:
 * Android from `CsuporkaApplication`, iOS from the `init()` of `iOSApp`.
 */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModules)
    }
}
