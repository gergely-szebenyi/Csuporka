package com.prekogdevs.csuporka.mobile.network

import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.utils.unwrapCancellationException
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.util.reflect.TypeInfo
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Calls the Csuporka backend at [baseUrl]. No function throws, except when the calling coroutine is
 * cancelled: every failure is a [DataError].
 *
 * Paths come from the contract's path objects, such as `RecipePaths`, and are always appended to
 * [baseUrl]. Bodies are contract types. For a response without a body, ask for [Unit].
 */
internal class ApiClient(val httpClient: HttpClient, val baseUrl: String) {

    suspend inline fun <reified T> get(
        path: String,
        query: Map<String, String> = emptyMap(),
    ): Result<T, DataError> =
        call(
            method = HttpMethod.Get,
            path = path,
            configureRequest = {
                query.forEach { [name, value] ->
                    parameter(name, value)
                }
            },
            readBody = { response -> response.body() },
        )

    suspend inline fun <reified T> post(path: String, body: Any? = null): Result<T, DataError> =
        call(
            method = HttpMethod.Post,
            path = path,
            configureRequest = { setJsonBody(body) },
            readBody = { response -> response.body() },
        )

    suspend inline fun <reified T> put(path: String, body: Any): Result<T, DataError> =
        call(
            method = HttpMethod.Put,
            path = path,
            configureRequest = { setJsonBody(body) },
            readBody = { response -> response.body() },
        )

    suspend inline fun <reified T> delete(path: String): Result<T, DataError> =
        call(
            method = HttpMethod.Delete,
            path = path,
            configureRequest = {},
            readBody = { response -> response.body() },
        )

    fun HttpRequestBuilder.setJsonBody(body: Any?) {
        if (body == null) return
        contentType(ContentType.Application.Json)
        setBody(body, TypeInfo(body::class))
    }

    suspend fun <T> call(
        method: HttpMethod,
        path: String,
        configureRequest: HttpRequestBuilder.() -> Unit,
        readBody: suspend (HttpResponse) -> T,
    ): Result<T, DataError> =
        try {
            val response = httpClient.request(baseUrl + path) {
                this.method = method
                configureRequest()
            }
            if (response.status.isSuccess()) {
                Result.Success(readBody(response))
            } else {
                Result.Error(response.toDataError())
            }
        } catch (e: Exception) {
            // Throws when the caller was cancelled. Ktor also wraps its own failures, such as a
            // timeout, into a CancellationException; those are unwrapped and mapped.
            currentCoroutineContext().ensureActive()
            Result.Error(e.unwrapCancellationException().toDataError())
        }
}
