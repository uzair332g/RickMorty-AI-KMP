package com.example.rickmortykmp.ai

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
        status == 429 -> AssistantError.QuotaExceeded
        status == 401 || status == 403 -> AssistantError.InvalidKey
        status == 400 && http.errorBody.orEmpty().contains("API_KEY_INVALID") -> AssistantError.InvalidKey
        status >= 500 -> AssistantError.ServiceUnavailable
        else -> AssistantError.Network
    }
}

private fun Throwable.isTimeout(): Boolean =
    this is HttpRequestTimeoutException || this is SocketTimeoutException || this is ConnectTimeoutException
