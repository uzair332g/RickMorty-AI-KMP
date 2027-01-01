package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.agent.exception.AIAgentMaxNumberOfIterationsReachedException
import ai.koog.http.client.KoogHttpClientException
import ai.koog.prompt.executor.clients.LLMClientException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AssistantErrorMappingTest {
    private fun httpError(status: Int, body: String = "") =
        LLMClientException("GoogleLLMClient", cause = KoogHttpClientException("GoogleLLMClient", status, body))

    @Test
    fun mapsMainFailureCases() {
        assertEquals(AssistantError.QuotaExceeded, httpError(429).toAssistantError())
        assertEquals(AssistantError.QuotaExceeded, httpError(402).toAssistantError())
        assertEquals(AssistantError.InvalidKey, httpError(400, """{"reason": "API_KEY_INVALID"}""").toAssistantError())
        assertEquals(AssistantError.ServiceUnavailable, httpError(400).toAssistantError())
        assertEquals(
            AssistantError.ServiceUnavailable,
            httpError(400, """{"error":{"code":"tool_use_failed"}}""").toAssistantError(),
        )
        assertEquals(AssistantError.ServiceUnavailable, httpError(503).toAssistantError())
        assertEquals(AssistantError.TooManySteps, AIAgentMaxNumberOfIterationsReachedException(20).toAssistantError())
        assertEquals(
            AssistantError.Timeout,
            LLMClientException(
                "GoogleLLMClient",
                cause = HttpRequestTimeoutException("https://example.com", 60_000),
            ).toAssistantError(),
        )
        assertEquals(AssistantError.Network, RuntimeException("Unable to resolve host").toAssistantError())
    }

    @Test
    fun logSummaryMasksKeyInUrlButKeepsCauseAndStatus() {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/m:generateContent?key=SECRET123&alt=sse"
        val error = LLMClientException(
            "GoogleLLMClient",
            cause = KoogHttpClientException("GoogleLLMClient", 503, "Socket timeout [url=$url]"),
        )

        val summary = error.toLogSummary()

        assertFalse("SECRET123" in summary, summary)
        assertTrue("key=***&alt=sse" in summary, summary)
        assertTrue("KoogHttpClientException [HTTP 503]" in summary, summary)
    }

    @Test
    fun logSummaryMasksKeyInGoogleErrorBody() {
        val body = "Permission denied:\nConsumer 'api_key:SECRET123' has been suspended."

        val summary = httpError(403, body).toLogSummary()

        assertFalse("SECRET123" in summary, summary)
        assertTrue("api_key:***" in summary, summary)
        assertFalse("\n" in summary, summary)
    }

    @Test
    fun logSummaryMasksKeysWrittenWithSpacesOrQuotes() {
        val bodies = mapOf(
            "api_key: SECRET123" to "api_key: ***",
            "x-goog-api-key: SECRET123" to "x-goog-api-key: ***",
            """{"api_key": "SECRET123"}""" to """{"api_key": "***"}""",
        )

        bodies.forEach { (body, masked) ->
            val summary = httpError(403, body).toLogSummary()

            assertFalse("SECRET123" in summary, summary)
            assertTrue(masked in summary, summary)
        }
    }
}
