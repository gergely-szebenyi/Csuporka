package com.prekogdevs.csuporka.mobile.network

import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.error.ProblemDto
import com.prekogdevs.csuporka.contract.json.ContractJson
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.toDomain
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.util.network.UnresolvedAddressException

/** The error an unsuccessful response stands for. */
internal suspend fun HttpResponse.toDataError(): DataError =
    readProblem()?.toDataError()
        ?: if (status.value in 500..599) DataError.Server else DataError.Unexpected

/**
 * The body as the contract's problem, whatever its content type, or `null` when it is not one. A
 * problem with an unknown code or a missing field is not readable.
 */
internal suspend fun HttpResponse.readProblem(): ProblemDto? {
    val body = bodyAsText()
    return try {
        ContractJson.decodeFromString<ProblemDto>(body)
    } catch (_: IllegalArgumentException) { // SerializationException is one
        null
    }
}

internal fun ProblemDto.toDataError(): DataError =
    when (code) {
        ErrorCode.VALIDATION_FAILED ->
            // Without field errors the problem breaks the contract, and a form would show nothing.
            if (fieldErrors.isEmpty()) DataError.Unexpected
            else DataError.Validation(fieldErrors.map { it.toDomain() })
        ErrorCode.UNAUTHENTICATED, ErrorCode.INVALID_REFRESH_TOKEN -> DataError.Unauthenticated
        ErrorCode.INVALID_PROVIDER_TOKEN -> DataError.SignInRejected
        ErrorCode.NOT_FOUND -> DataError.NotFound
        ErrorCode.DAY_ALREADY_PLANNED -> DataError.DayAlreadyPlanned
        ErrorCode.PAST_DAY_READ_ONLY -> DataError.PastDayReadOnly
        ErrorCode.LIMIT_REACHED -> DataError.LimitReached
        ErrorCode.CONFLICT -> DataError.Conflict
        ErrorCode.INTERNAL_ERROR -> DataError.Server
        ErrorCode.MALFORMED_REQUEST,
        ErrorCode.UNSUPPORTED_MEDIA_TYPE,
        ErrorCode.ROUTE_NOT_FOUND -> DataError.Unexpected
    }

/** The error of a request that ended with this exception instead of a readable response. */
internal fun Throwable.toDataError(): DataError =
    when {
        this is HttpRequestTimeoutException ||
            this is ConnectTimeoutException ||
            this is SocketTimeoutException ||
            isPlatformTimeout() -> DataError.Timeout
        this is UnresolvedAddressException || isPlatformConnectionFailure() -> DataError.NoConnection
        else -> DataError.Unexpected
    }
