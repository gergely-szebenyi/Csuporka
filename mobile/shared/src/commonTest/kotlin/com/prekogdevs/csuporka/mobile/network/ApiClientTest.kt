package com.prekogdevs.csuporka.mobile.network

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.contract.auth.AuthPaths
import com.prekogdevs.csuporka.contract.auth.RefreshRequestDto
import com.prekogdevs.csuporka.contract.auth.TokenPairDto
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.FieldError
import com.prekogdevs.csuporka.mobile.domain.result.FieldErrorCode
import com.prekogdevs.csuporka.mobile.domain.result.Result
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.util.network.UnresolvedAddressException
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.writeStringUtf8
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest

class ApiClientTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun TestScope.apiClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): ApiClient {
        val engine = MockEngine(
            MockEngineConfig().apply {
                dispatcher = StandardTestDispatcher(testScheduler)
                addHandler { request ->
                    requests += request
                    handler(request)
                }
            }
        )
        return ApiClient(createHttpClient(engine), baseUrl = "http://backend.test:8080")
    }

    private fun TestScope.answering(
        status: Int,
        body: String = "",
        contentType: String = "application/json",
    ): ApiClient = apiClient {
        respond(body, HttpStatusCode.fromValue(status), headersOf(HttpHeaders.ContentType, contentType))
    }

    private fun problem(status: Int, code: String, fieldErrors: String = "") =
        """{"type":"about:blank","status":$status,"code":"$code","title":"t","detail":"d","fieldErrors":[$fieldErrors]}"""

    private suspend fun ApiClient.load(): Result<TokenPairDto, DataError> = get("/api/things")

    private val tokensJson = """{"accessToken":"a","refreshToken":"r"}"""

    // Requests

    @Test
    fun get_sendsThePathAndTheQueryToTheBaseUrl() = runTest {
        answering(200, tokensJson).get<TokenPairDto>("/api/plan", mapOf("from" to "2026-12-18"))

        val request = requests.single()
        assertThat(request.method).isEqualTo(HttpMethod.Get)
        assertThat(request.url.toString()).isEqualTo("http://backend.test:8080/api/plan?from=2026-12-18")
    }

    @Test
    fun post_sendsTheContractsJson() = runTest {
        val result = answering(200, tokensJson)
            .post<TokenPairDto>(AuthPaths.REFRESH, RefreshRequestDto(refreshToken = "old"))

        val request = requests.single()
        assertThat(result).isEqualTo(Result.Success(TokenPairDto(accessToken = "a", refreshToken = "r")))
        assertThat(request.method).isEqualTo(HttpMethod.Post)
        assertThat(request.body.contentType?.withoutParameters()).isEqualTo(ContentType.Application.Json)
        assertThat(request.body.toByteArray().decodeToString()).isEqualTo("""{"refreshToken":"old"}""")
    }

    @Test
    fun post_withoutABodySendsNone() = runTest {
        val result = answering(204).post<Unit>(AuthPaths.LOGOUT)

        assertThat(result).isEqualTo(Result.Success(Unit))
        assertThat(requests.single().body.toByteArray().toList()).isEmpty()
    }

    @Test
    fun put_sendsTheContractsJson() = runTest {
        answering(200, tokensJson).put<TokenPairDto>("/api/things/1", RefreshRequestDto(refreshToken = "x"))

        val request = requests.single()
        assertThat(request.method).isEqualTo(HttpMethod.Put)
        assertThat(request.body.toByteArray().decodeToString()).isEqualTo("""{"refreshToken":"x"}""")
    }

    @Test
    fun delete_succeedsWithoutABody() = runTest {
        val result = answering(204).delete<Unit>("/api/things/1")

        assertThat(result).isEqualTo(Result.Success(Unit))
        assertThat(requests.single().method).isEqualTo(HttpMethod.Delete)
    }

    // Responses

    @Test
    fun unknownResponseFieldIsIgnored() = runTest {
        val result = answering(200, """{"accessToken":"a","color":"red","refreshToken":"r"}""").load()

        assertThat(result).isEqualTo(Result.Success(TokenPairDto(accessToken = "a", refreshToken = "r")))
    }

    @Test
    fun successWithAMissingFieldIsUnexpected() = runTest {
        assertThat(answering(200, """{"accessToken":"a"}""").load()).isEqualTo(Result.Error(DataError.Unexpected))
    }

    @Test
    fun successWithAnotherContentTypeIsUnexpected() = runTest {
        assertThat(answering(200, "<html>", "text/html").load()).isEqualTo(Result.Error(DataError.Unexpected))
    }

    @Test
    fun everyErrorCodeDecidesTheErrorWhateverTheStatus() = runTest {
        val expected = mapOf(
            ErrorCode.MALFORMED_REQUEST to DataError.Unexpected,
            ErrorCode.UNSUPPORTED_MEDIA_TYPE to DataError.Unexpected,
            ErrorCode.UNAUTHENTICATED to DataError.Unauthenticated,
            ErrorCode.INVALID_PROVIDER_TOKEN to DataError.SignInRejected,
            ErrorCode.INVALID_REFRESH_TOKEN to DataError.Unauthenticated,
            ErrorCode.NOT_FOUND to DataError.NotFound,
            ErrorCode.ROUTE_NOT_FOUND to DataError.Unexpected,
            ErrorCode.DAY_ALREADY_PLANNED to DataError.DayAlreadyPlanned,
            ErrorCode.PAST_DAY_READ_ONLY to DataError.PastDayReadOnly,
            ErrorCode.LIMIT_REACHED to DataError.LimitReached,
            ErrorCode.CONFLICT to DataError.Conflict,
            ErrorCode.INTERNAL_ERROR to DataError.Server,
        )
        assertThat(ErrorCode.entries - expected.keys).containsExactly(ErrorCode.VALIDATION_FAILED)

        for ((code, error) in expected) {
            val result = answering(418, problem(418, code.name), "application/problem+json").load()

            assertThat(result, name = code.name).isEqualTo(Result.Error(error))
        }
    }

    @Test
    fun validationErrorKeepsEveryFieldErrorInOrder() = runTest {
        val fieldErrors = """{"field":"name","code":"TOO_LONG","min":null,"max":100},""" +
            """{"field":"ingredients[2].name","code":"REQUIRED","min":null,"max":null}"""

        val result = answering(400, problem(400, "VALIDATION_FAILED", fieldErrors)).load()

        assertThat(result).isEqualTo(
            Result.Error(
                DataError.Validation(
                    listOf(
                        FieldError("name", FieldErrorCode.TOO_LONG, min = null, max = 100),
                        FieldError("ingredients[2].name", FieldErrorCode.REQUIRED, min = null, max = null),
                    )
                )
            )
        )
    }

    @Test
    fun validationErrorWithoutFieldErrorsIsUnexpected() = runTest {
        assertThat(answering(400, problem(400, "VALIDATION_FAILED")).load())
            .isEqualTo(Result.Error(DataError.Unexpected))
    }

    @Test
    fun problemIsReadWhateverItsContentType() = runTest {
        assertThat(answering(404, problem(404, "NOT_FOUND"), "text/plain").load())
            .isEqualTo(Result.Error(DataError.NotFound))
    }

    @Test
    fun htmlPageFromTheProxyIsAServerError() = runTest {
        for (status in listOf(502, 503, 504)) {
            assertThat(answering(status, "<html>Bad gateway</html>", "text/html").load())
                .isEqualTo(Result.Error(DataError.Server))
        }
    }

    @Test
    fun withoutAProblemOnlyA5xxStatusIsAServerError() = runTest {
        for ((status, error) in listOf(
            499 to DataError.Unexpected,
            500 to DataError.Server,
            599 to DataError.Server,
            600 to DataError.Unexpected,
        )) {
            assertThat(answering(status).load(), name = "$status").isEqualTo(Result.Error(error))
        }
    }

    @Test
    fun aProblemThatArrivesInPartsIsRead() = runTest {
        val text = problem(404, "NOT_FOUND")
        val client = apiClient {
            val body = ByteChannel(autoFlush = true)
            launch {
                text.chunked(text.length / 2).forEach { part ->
                    delay(1_000)
                    body.writeStringUtf8(part)
                }
                body.close()
            }
            respond(body, HttpStatusCode.NotFound)
        }

        val error = client.httpClient.prepareGet("http://backend.test").execute { it.toDataError() }

        assertThat(error).isEqualTo(DataError.NotFound)
    }

    @Test
    fun theBodyIsReadBeforeTheCallSucceeds() = runTest {
        val result = answering(200, "text").call(HttpMethod.Get, "/", configureRequest = {}) {
            delay(1_000)
            it.bodyAsText()
        }

        assertThat(result).isEqualTo(Result.Success("text"))
    }

    @Test
    fun unauthorizedWithoutAProblemIsUnexpected() = runTest {
        assertThat(answering(401).load()).isEqualTo(Result.Error(DataError.Unexpected))
    }

    @Test
    fun unknownErrorCodeIsUnexpected() = runTest {
        assertThat(answering(409, problem(409, "TEAPOT")).load()).isEqualTo(Result.Error(DataError.Unexpected))
    }

    // Never sent twice

    @Test
    fun redirectIsNotFollowed() = runTest {
        val client = apiClient {
            respond("", HttpStatusCode.Found, headersOf(HttpHeaders.Location, "http://other.test/"))
        }

        assertThat(client.load()).isEqualTo(Result.Error(DataError.Unexpected))
        assertThat(requests).hasSize(1)
    }

    @Test
    fun failedPostIsNotSentAgain() = runTest {
        val result = answering(500, problem(500, "INTERNAL_ERROR")).post<Unit>("/api/things")

        assertThat(result).isEqualTo(Result.Error(DataError.Server))
        assertThat(requests).hasSize(1)
    }

    // No response

    @OptIn(ExperimentalCoroutinesApi::class) // currentTime
    @Test
    fun requestWithoutAnAnswerTimesOutAfter30Seconds() = runTest {
        val result = apiClient { awaitCancellation() }.post<Unit>("/api/things")

        assertThat(result).isEqualTo(Result.Error(DataError.Timeout))
        assertThat(currentTime).isEqualTo(30_000L)
        assertThat(requests).hasSize(1)
    }

    @Test
    fun everyRequestHasTheTimeoutsForConnectingAndForSilence() = runTest {
        answering(204).delete<Unit>("/api/things/1")

        val timeouts = requests.single().getCapabilityOrNull(HttpTimeoutCapability)
        assertThat(timeouts?.connectTimeoutMillis).isEqualTo(10_000L)
        assertThat(timeouts?.socketTimeoutMillis).isEqualTo(30_000L)
    }

    @Test
    fun unresolvedHostIsNoConnection() = runTest {
        assertThat(apiClient { throw UnresolvedAddressException() }.load())
            .isEqualTo(Result.Error(DataError.NoConnection))
    }

    @Test
    fun anyOtherExceptionIsUnexpected() = runTest {
        assertThat(apiClient { throw IllegalStateException("bug") }.load())
            .isEqualTo(Result.Error(DataError.Unexpected))
    }

    @Test
    fun cancelledRequestReportsNothing() = runTest {
        val started = CompletableDeferred<Unit>()
        val client = apiClient {
            started.complete(Unit)
            awaitCancellation()
        }
        val results = mutableListOf<Result<TokenPairDto, DataError>>()

        val job = launch { results += client.load() }
        started.await()
        job.cancel()
        job.join()

        assertThat(job.isCancelled).isTrue()
        assertThat(results).isEmpty()
    }
}
