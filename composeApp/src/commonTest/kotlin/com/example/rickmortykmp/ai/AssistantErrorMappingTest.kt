package com.example.rickmortykmp.ai

import ai.koog.agents.core.agent.exception.AIAgentMaxNumberOfIterationsReachedException
import ai.koog.http.client.KoogHttpClientException
import ai.koog.prompt.executor.clients.LLMClientException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlin.test.Test
import kotlin.test.assertEquals

class AssistantErrorMappingTest {
    private fun httpError(status: Int, body: String = "") =
        LLMClientException("GoogleLLMClient", cause = KoogHttpClientException("GoogleLLMClient", status, body))

    @Test
    fun mapsMainFailureCases() {
        assertEquals(AssistantError.QuotaExceeded, httpError(429).toAssistantError())
        assertEquals(AssistantError.InvalidKey, httpError(400, """{"reason": "API_KEY_INVALID"}""").toAssistantError())
        assertEquals(AssistantError.ServiceUnavailable, httpError(503).toAssistantError())
        assertEquals(AssistantError.TooManySteps, AIAgentMaxNumberOfIterationsReachedException(20).toAssistantError())
        assertEquals(
            AssistantError.Timeout,
            LLMClientException("GoogleLLMClient", cause = HttpRequestTimeoutException("https://example.com", 60_000)).toAssistantError()
        )
        assertEquals(AssistantError.Network, RuntimeException("Unable to resolve host").toAssistantError())
    }
}
