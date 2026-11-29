package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.exception.AIAgentMaxNumberOfIterationsReachedException
import ai.koog.http.client.KoogHttpClientException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException

// Koog wraps HTTP errors in client exceptions, so look through the whole cause chain.
internal fun Throwable.toAssistantError(): AssistantError {
    val chain = generateSequence(this) { it.cause }.toList()
    if (chain.any { it is AIAgentMaxNumberOfIterationsReachedException }) return AssistantError.TooManySteps
    if (chain.any { it.isTimeout() }) return AssistantError.Timeout

    val http = chain.filterIsInstance<KoogHttpClientException>().firstOrNull { it.statusCode != null }
        ?: return AssistantError.Network
    val status = http.statusCode ?: return AssistantError.Network
    return when {
        status == 429 || status == 402 -> AssistantError.QuotaExceeded
        status == 401 || status == 403 -> AssistantError.InvalidKey
        status == 400 && http.errorBody.orEmpty().contains("API_KEY_INVALID") -> AssistantError.InvalidKey
        status >= 500 -> AssistantError.ServiceUnavailable
        else -> AssistantError.Network
    }
}

private fun Throwable.isTimeout(): Boolean =
    this is HttpRequestTimeoutException || this is SocketTimeoutException || this is ConnectTimeoutException

// Matches "key=..." in URLs and "api_key:..." in Google error bodies.
private val SECRET_PARAM = Regex("""(?i)\b(key|api_key|apikey|access_token)([=:])[^&\s\]"',]+""")
private val WHITESPACE = Regex("""\s+""")

// The cause chain as one line for logs, with secrets masked. Used instead of the raw exception,
// whose messages can contain request URLs and error bodies. Release builds also print to logcat, so this applies everywhere.
internal fun Throwable.toLogSummary(): String =
    generateSequence(this) { it.cause }.joinToString(" <- ") { error ->
        val status = (error as? KoogHttpClientException)?.statusCode?.let { " [HTTP $it]" }.orEmpty()
        val message = error.message
            ?.let { ": " + it.replace(SECRET_PARAM, "$1$2***").replace(WHITESPACE, " ").trim() }
            .orEmpty()
        (error::class.simpleName ?: "Throwable") + status + message
    }
