package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.auth.authModule
import com.prekogdevs.csuporka.mobile.config.configModule
import com.prekogdevs.csuporka.mobile.network.networkModule
import com.prekogdevs.csuporka.mobile.notifications.notificationsModule
import com.prekogdevs.csuporka.mobile.planner.plannerModule
import com.prekogdevs.csuporka.mobile.profile.profileModule
import com.prekogdevs.csuporka.mobile.recipes.recipesModule
import com.prekogdevs.csuporka.mobile.shopping.shoppingModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Every Koin module of the app. */
val appModules = listOf(
    configModule,
    networkModule,
    authModule,
    recipesModule,
    plannerModule,
    shoppingModule,
    profileModule,
    notificationsModule,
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
