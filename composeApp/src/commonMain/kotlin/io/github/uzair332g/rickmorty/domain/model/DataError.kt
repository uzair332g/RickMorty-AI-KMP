package io.github.uzair332g.rickmorty.domain.model

enum class DataError(val description: String) {
    NoConnection("Couldn't reach the Rick and Morty API."),
    NotFound("Not found."),
    Server("The Rick and Morty API is having problems."),
    Unknown("The Rick and Morty API sent an unexpected response."),
}

/** A failed data request. Repositories return it inside a failed [Result]. */
class DataException(val error: DataError, cause: Throwable? = null) : Exception(error.description, cause)

/** The [DataError] behind a failed [Result]. Any other exception counts as [DataError.Unknown]. */
fun Throwable.toDataError(): DataError = (this as? DataException)?.error ?: DataError.Unknown
