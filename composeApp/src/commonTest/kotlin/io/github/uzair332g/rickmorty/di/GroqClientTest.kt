package io.github.uzair332g.rickmorty.di

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.message.MessagePart
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GroqClientTest {

    // Groq adds fields OpenAI doesn't have ("reasoning", "x_groq", "queue_time"); they must not break parsing.
    private val toolCallResponse = """
        {
          "id": "chatcmpl-1", "object": "chat.completion", "created": 1730241104, "model": "openai/gpt-oss-120b",
          "choices": [{
            "index": 0, "logprobs": null, "finish_reason": "tool_calls",
            "message": {
              "role": "assistant", "reasoning": "Look it up.",
              "tool_calls": [{
                "id": "call_1", "type": "function",
                "function": {"name": "search_characters", "arguments": "{\"status\":\"dead\"}"}
              }]
            }
          }],
          "usage": {"queue_time": 0.03, "prompt_tokens": 18, "completion_tokens": 5, "total_tokens": 23},
          "service_tier": "on_demand", "x_groq": {"id": "req_1"}
        }
    """.trimIndent()

    @Test
    fun callsGroqWithKeyInHeaderAndReadsToolCall() = runTest {
        val engine = MockEngine {
            respond(toolCallResponse, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }

        val message = groqClient("SECRET123", HttpClient(engine))
            .execute(prompt("test") { user("Who is dead?") }, GROQ_MODEL, emptyList())

        val request = engine.requestHistory.single()
        assertEquals("https://api.groq.com/openai/v1/chat/completions", request.url.toString())
        assertEquals("Bearer SECRET123", request.headers[HttpHeaders.Authorization])
        assertEquals("search_characters", message.parts.filterIsInstance<MessagePart.Tool.Call>().single().tool)
    }
}
