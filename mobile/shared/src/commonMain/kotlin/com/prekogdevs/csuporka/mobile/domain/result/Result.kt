package com.prekogdevs.csuporka.mobile.domain.result

/**
 * The outcome of an operation that either succeeds with [D] or fails with the typed error [E].
 *
 * Outside this package, import it as `com.prekogdevs.csuporka.mobile.domain.result.Result`, which
 * also hides `kotlin.Result`.
 */
sealed interface Result<out D, out E : DomainError> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E : DomainError>(val error: E) : Result<Nothing, E>
}

/** A [Result] that carries no data when it succeeds. */
typealias EmptyResult<E> = Result<Unit, E>

/** Transforms the data of a [Result.Success] with [map]; a [Result.Error] passes through unchanged. */
inline fun <T, E : DomainError, R> Result<T, E>.map(map: (T) -> R): Result<R, E> =
    when (this) {
        is Result.Error -> Result.Error(error)
        is Result.Success -> Result.Success(map(data))
    }

/** Runs [action] on the data of a [Result.Success], and returns this result. */
inline fun <T, E : DomainError> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> =
    when (this) {
        is Result.Error -> this
        is Result.Success -> {
            action(data)
            this
        }
    }

/** Runs [action] on the error of a [Result.Error], and returns this result. */
inline fun <T, E : DomainError> Result<T, E>.onFailure(action: (E) -> Unit): Result<T, E> =
    when (this) {
        is Result.Error -> {
            action(error)
            this
        }
        is Result.Success -> this
    }

/** Drops the data of a [Result.Success]; a [Result.Error] passes through unchanged. */
fun <T, E : DomainError> Result<T, E>.asEmptyResult(): EmptyResult<E> = map { }
