package io.github.uzair332g.rickmorty.server

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpStatusCode
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import java.net.URI
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.net.http.HttpClient as JavaHttpClient

// Runs the real server on a free port; only the calls to the AI providers are mocked.
class AiProxyTest {

    private val geminiPath = "/gemini/v1beta/models/$GEMINI_MODEL:generateContent"
    private val groqPath = "/groq/v1/chat/completions"
    private val groqBody = groqBody(GROQ_MODELS.first())

    private fun groqBody(model: String) = """{"model":"$model","messages":[]}"""

    private fun answering(status: HttpStatusCode = HttpStatusCode.OK, body: String = """{"ok":true}""") =
        MockEngine { respond(body, status) }

    private fun withProxy(
        engine: MockEngine,
        config: ProxyConfig = ProxyConfig(geminiKey = "GEMINI_SECRET", groqKey = "GROQ_SECRET"),
        test: suspend (post: (path: String, body: String) -> HttpResponse<String>) -> Unit,
    ) = runBlocking {
        val server = embeddedServer(CIO, port = 0, host = "127.0.0.1") { aiProxy(config, HttpClient(engine)) }
        server.start()
        try {
            val port = server.engine.resolvedConnectors().first().port
            test { path, body ->
                val request = HttpRequest.newBuilder(URI("http://127.0.0.1:$port$path"))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", "from-app")
                    .header("Authorization", "Bearer from-app")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build()
                JavaHttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
            }
        } finally {
            server.stop(0, 0)
        }
    }

    @Test
    fun forwardsGeminiCallWithServerKey() {
        val engine = answering()
        withProxy(engine) { post ->
            val response = post(geminiPath, """{"contents":[]}""")

            assertEquals(200, response.statusCode())
            assertEquals("""{"ok":true}""", response.body())
            val sent = engine.requestHistory.single()
            assertEquals(
                "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent",
                sent.url.toString(),
            )
            assertEquals(listOf("GEMINI_SECRET"), sent.headers.getAll("x-goog-api-key"))
            assertEquals(
                """{"contents":[],"generationConfig":{"maxOutputTokens":$MAX_OUTPUT_TOKENS}}""",
                sent.body.toByteArray().decodeToString(),
            )
            assertFalse("Authorization" in sent.headers.names())
        }
    }

    @Test
    fun forwardsGroqCallWithServerKey() {
        val engine = answering()
        withProxy(engine) { post ->
            GROQ_MODELS.forEach { assertEquals(200, post(groqPath, groqBody(it)).statusCode(), it) }

            assertEquals(GROQ_MODELS.size, engine.requestHistory.size)
            engine.requestHistory.forEach { sent ->
                assertEquals("https://api.groq.com/openai/v1/chat/completions", sent.url.toString())
                assertEquals(listOf("Bearer GROQ_SECRET"), sent.headers.getAll("Authorization"))
            }
        }
    }

    @Test
    fun refusesOtherModelsAndLargeBodiesWithoutCallingAProvider() {
        val engine = answering()
        withProxy(engine) { post ->
            assertEquals(404, post("/gemini/v1beta/models/gemini-other:generateContent", "{}").statusCode())
            assertEquals(400, post(groqPath, """{"model":"other"}""").statusCode())
            assertEquals(400, post(groqPath, "not json").statusCode())
            assertEquals(413, post(geminiPath, "x".repeat(256 * 1024 + 1)).statusCode())
            assertTrue(engine.requestHistory.isEmpty())
        }
    }

    @Test
    fun capsOutputTokensAndRefusesMoreThanOneAnswer() {
        val engine = answering()
        withProxy(engine) { post ->
            val model = GROQ_MODELS.first()
            assertEquals(200, post(groqPath, """{"model":"$model","max_tokens":100000}""").statusCode())
            assertEquals(200, post(groqPath, """{"model":"$model","max_completion_tokens":50,"n":1}""").statusCode())
            assertEquals(400, post(groqPath, """{"model":"$model","n":4}""").statusCode())
            assertEquals(400, post(geminiPath, """{"generationConfig":{"candidateCount":2}}""").statusCode())
            assertEquals(200, post(geminiPath, """{"generationConfig":{"maxOutputTokens":99999}}""").statusCode())

            val sent = engine.requestHistory.map { it.body.toByteArray().decodeToString() }
            assertEquals(
                listOf(
                    """{"model":"$model","max_completion_tokens":$MAX_OUTPUT_TOKENS}""",
                    """{"model":"$model","max_completion_tokens":50,"n":1}""",
                    """{"generationConfig":{"maxOutputTokens":$MAX_OUTPUT_TOKENS}}""",
                ),
                sent,
            )
        }
    }

    @Test
    fun answers429WhenTheClientLimitIsReached() {
        val engine = answering()
        val config = ProxyConfig("GEMINI_SECRET", "GROQ_SECRET", callsPerClientPerDay = 1)
        withProxy(engine, config) { post ->
            assertEquals(200, post(geminiPath, "{}").statusCode())
            assertEquals(429, post(groqPath, groqBody).statusCode())
            assertEquals(1, engine.requestHistory.size)
        }
    }

    @Test
    fun hidesProviderErrorTextBecauseItCanContainTheKey() {
        val suspended = answering(HttpStatusCode.Forbidden, "Consumer 'api_key:GEMINI_SECRET' has been suspended.")
        withProxy(suspended) { post ->
            val response = post(geminiPath, "{}")

            assertEquals(502, response.statusCode())
            assertFalse("GEMINI_SECRET" in response.body(), response.body())
        }
    }

    @Test
    fun passesOnQuotaAndOutageSoTheAppCanSwitchProvider() {
        withProxy(answering(HttpStatusCode.TooManyRequests)) { post ->
            assertEquals(429, post(geminiPath, "{}").statusCode())
        }
        withProxy(answering(HttpStatusCode.PaymentRequired)) { post ->
            assertEquals(402, post(geminiPath, "{}").statusCode())
        }
        withProxy(answering(HttpStatusCode.ServiceUnavailable)) { post ->
            assertEquals(503, post(geminiPath, "{}").statusCode())
        }
        withProxy(MockEngine { throw IOException("offline") }) { post ->
            assertEquals(502, post(geminiPath, "{}").statusCode())
        }
        withProxy(answering(), ProxyConfig(geminiKey = null, groqKey = "GROQ_SECRET")) { post ->
            assertEquals(503, post(geminiPath, "{}").statusCode())
        }
    }

    @Test
    fun mapsToolUseFailedTo502AndNormalizesStatusDescriptions() {
        val toolError = answering(
            HttpStatusCode(400, ""),
            """{"error":{"code":"tool_use_failed","message":"Failed with GROQ_SECRET"}}""",
        )
        withProxy(toolError) { post ->
            val response = post(groqPath, groqBody)

            assertEquals(502, response.statusCode())
            assertTrue("Bad Gateway" in response.body(), response.body())
            assertFalse("GROQ_SECRET" in response.body(), response.body())
        }

        val badRequest = answering(
            HttpStatusCode(400, ""),
            """{"error":{"message":"Invalid request with GROQ_SECRET"}}""",
        )
        withProxy(badRequest) { post ->
            val response = post(groqPath, groqBody)

            assertEquals(400, response.statusCode())
            assertTrue("Bad Request" in response.body(), response.body())
            assertFalse("GROQ_SECRET" in response.body(), response.body())
        }
    }
}
