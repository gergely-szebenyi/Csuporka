package com.prekogdevs.csuporka.mobile.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorTimedOut

internal actual val defaultLocalHost: String = "localhost"

/** `URLSession` has no setting for its retries; it repeats only idempotent requests, never a `POST`. */
internal actual fun createHttpEngine(): HttpClientEngine = Darwin.create()

internal actual fun Throwable.isPlatformTimeout(): Boolean =
    isUrlError() && (this as DarwinHttpRequestException).origin.code == NSURLErrorTimedOut

internal actual fun Throwable.isPlatformConnectionFailure(): Boolean = isUrlError()

private fun Throwable.isUrlError(): Boolean =
    this is DarwinHttpRequestException && origin.domain == NSURLErrorDomain
