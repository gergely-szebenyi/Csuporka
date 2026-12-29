package com.prekogdevs.csuporka.mobile.network

import com.prekogdevs.csuporka.contract.json.ContractJson
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.seconds

private val connectTimeout = 10.seconds
private val socketTimeout = 30.seconds
private val requestTimeout = 30.seconds

/**
 * The HTTP client of the app, on the given [engine].
 *
 * It has no retry plugin, because a create, a sign-in and a refresh must never be resent
 * (`openspec/specs/contract/api-conventions`, "Creates are not resent automatically"), and no
 * logging, because logs must hold no tokens (`openspec/specs/contract/api-auth-tokens`).
 */
internal fun createHttpClient(engine: HttpClientEngine): HttpClient =
    HttpClient(engine) {
        expectSuccess = false
        followRedirects = false
        install(ContentNegotiation) { json(ContractJson) }
        install(HttpTimeout) {
            // The iOS engine has no connect timeout and ignores this one.
            connectTimeoutMillis = connectTimeout.inWholeMilliseconds
            socketTimeoutMillis = socketTimeout.inWholeMilliseconds
            requestTimeoutMillis = requestTimeout.inWholeMilliseconds
        }
    }
