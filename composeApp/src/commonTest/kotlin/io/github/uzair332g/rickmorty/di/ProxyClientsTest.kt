package io.github.uzair332g.rickmorty.di

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.LLMClient
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.llm.LLModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ProxyClientsTest {

    private suspend fun calledUrl(model: LLModel, client: (HttpClient) -> LLMClient): String {
        val engine = MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }
        runCatching { client(HttpClient(engine)).execute(prompt("test") { user("Hi") }, model, emptyList()) }
        return engine.requestHistory.single().url.toString()
    }

    @Test
    fun callsProxyPaths() = runTest {
        assertEquals(
            "https://proxy.test/gemini/v1beta/models/gemini-3.5-flash-lite:generateContent",
            calledUrl(GoogleModels.Gemini3_5FlashLite) { geminiClient("proxy", it, "https://proxy.test/gemini") },
        )
        assertEquals(
            "https://proxy.test/groq/v1/chat/completions",
            calledUrl(GROQ_MODEL) { groqClient("proxy", it, "https://proxy.test/groq") },
        )
    }
}
