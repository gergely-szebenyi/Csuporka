package com.prekogdevs.csuporka.mobile.network

import io.ktor.client.engine.HttpClientEngine

/** The developer's computer, as the Android emulator or the iOS simulator sees it. */
internal expect val defaultLocalHost: String

/** The platform's HTTP engine. It never resends a `POST` on its own. */
internal expect fun createHttpEngine(): HttpClientEngine

/** Whether the platform's network stack gave up waiting. */
internal expect fun Throwable.isPlatformTimeout(): Boolean

/** Whether the platform's network stack could not reach the backend, or lost the connection. */
internal expect fun Throwable.isPlatformConnectionFailure(): Boolean
