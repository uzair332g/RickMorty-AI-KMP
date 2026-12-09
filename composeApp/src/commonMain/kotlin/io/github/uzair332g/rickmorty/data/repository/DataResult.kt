package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.DataException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a data request. A failure becomes a [DataException] with the [DataError] the app shows.
 * Unlike runCatching, cancellation is rethrown, so leaving a screen mid-request doesn't turn into an error.
 */
// Every failure of a data request has to become a DataError, so all exceptions are caught on purpose.
@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> dataResult(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(DataException(e.classify(), e))
}

// Network failures and timeouts are IOExceptions on every engine (OkHttp and Darwin).
private fun Exception.classify(): DataError = when (this) {
    is ResponseException -> when {
        response.status == HttpStatusCode.NotFound -> DataError.NotFound
        response.status.value >= HttpStatusCode.InternalServerError.value -> DataError.Server
        else -> DataError.Unknown
    }

    is IOException -> DataError.NoConnection

    else -> DataError.Unknown
}
