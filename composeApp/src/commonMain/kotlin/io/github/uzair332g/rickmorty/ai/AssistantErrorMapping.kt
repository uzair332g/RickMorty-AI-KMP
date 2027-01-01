package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.exception.AIAgentMaxNumberOfIterationsReachedException
import ai.koog.http.client.KoogHttpClientException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode.Companion.BadRequest
import io.ktor.http.HttpStatusCode.Companion.Forbidden
import io.ktor.http.HttpStatusCode.Companion.InternalServerError
import io.ktor.http.HttpStatusCode.Companion.PaymentRequired
import io.ktor.http.HttpStatusCode.Companion.TooManyRequests
import io.ktor.http.HttpStatusCode.Companion.Unauthorized

// Koog wraps HTTP errors in client exceptions, so look through the whole cause chain.
internal fun Throwable.toAssistantError(): AssistantError {
    val chain = generateSequence(this) { it.cause }.toList()
    val http = chain.filterIsInstance<KoogHttpClientException>().firstOrNull { it.statusCode != null }
    val status = http?.statusCode
    return when {
        chain.any { it is AIAgentMaxNumberOfIterationsReachedException } -> AssistantError.TooManySteps
        chain.any { it.isTimeout() } -> AssistantError.Timeout
        status == null -> AssistantError.Network
        status == TooManyRequests.value || status == PaymentRequired.value -> AssistantError.QuotaExceeded
        status == Unauthorized.value || status == Forbidden.value -> AssistantError.InvalidKey
        status == BadRequest.value && http.errorBody.orEmpty().contains("API_KEY_INVALID") -> AssistantError.InvalidKey
        status == BadRequest.value -> AssistantError.ServiceUnavailable
        status >= InternalServerError.value -> AssistantError.ServiceUnavailable
        else -> AssistantError.Network
    }
}

private fun Throwable.isTimeout(): Boolean =
    this is HttpRequestTimeoutException || this is SocketTimeoutException || this is ConnectTimeoutException

// Matches "key=..." in URLs and "api_key:..." in Google error bodies, also with spaces or JSON quotes.
private val SECRET_PARAM =
    Regex("""(?i)\b(key|api_key|apikey|access_token)(["']?[ \t]*[=:][ \t]*["']?)[^&\s\]"',]+""")
private val WHITESPACE = Regex("""\s+""")

// The cause chain as one line for logs, with secrets masked. Used instead of the raw exception,
// whose messages can contain request URLs and error bodies. Release builds also print to logcat,
// so this applies everywhere.
internal fun Throwable.toLogSummary(): String = generateSequence(this) { it.cause }.joinToString(" <- ") { error ->
    val status = (error as? KoogHttpClientException)?.statusCode?.let { " [HTTP $it]" }.orEmpty()
    val message = error.message
        ?.let { ": " + it.replace(SECRET_PARAM, "$1$2***").replace(WHITESPACE, " ").trim() }
        .orEmpty()
    (error::class.simpleName ?: "Throwable") + status + message
}
