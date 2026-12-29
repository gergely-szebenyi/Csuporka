package com.prekogdevs.csuporka.mobile.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import java.io.IOException
import java.net.SocketTimeoutException

internal actual val defaultLocalHost: String = "10.0.2.2"

internal actual fun createHttpEngine(): HttpClientEngine =
    OkHttp.create {
        config { retryOnConnectionFailure(false) }
    }

internal actual fun Throwable.isPlatformTimeout(): Boolean = this is SocketTimeoutException

internal actual fun Throwable.isPlatformConnectionFailure(): Boolean = this is IOException
