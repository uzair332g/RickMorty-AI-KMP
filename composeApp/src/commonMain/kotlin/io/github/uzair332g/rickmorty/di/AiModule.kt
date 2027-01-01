package io.github.uzair332g.rickmorty.di

import ai.koog.http.client.ktor.KtorKoogHttpClient
import ai.koog.prompt.executor.clients.ConnectionTimeoutConfig
import ai.koog.prompt.executor.clients.google.GoogleClientSettings
import ai.koog.prompt.executor.clients.google.GoogleLLMClient
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.clients.openai.OpenAIClientSettings
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
import io.github.uzair332g.rickmorty.BuildKonfig
import io.github.uzair332g.rickmorty.ai.AiAssistant
import io.github.uzair332g.rickmorty.ai.FallbackAiAssistant
import io.github.uzair332g.rickmorty.ai.KoogAiAssistant
import io.github.uzair332g.rickmorty.ai.MissingKeyAiAssistant
import io.github.uzair332g.rickmorty.ai.MultiverseTools
import io.github.uzair332g.rickmorty.ai.multiverseToolRegistry
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import kotlin.time.Duration.Companion.seconds

private val GEMINI_MODEL = GoogleModels.Gemini3_5FlashLite

// Koog waits 15 minutes by default, so a stalled model call looked like endless "thinking".
// These limits apply to each model call, not the whole answer.
private val MODEL_TIMEOUTS = ConnectionTimeoutConfig(
    requestTimeoutMillis = 60_000,
    connectTimeoutMillis = 15_000,
    socketTimeoutMillis = 30_000,
)

private val WARM_UP_TIMEOUT = 10.seconds

private const val GEMINI_URL = "https://generativelanguage.googleapis.com"
private const val GROQ_URL = "https://api.groq.com/openai"

// The clients always send a key. The proxy ignores this one and adds the real key.
private const val PROXY_KEY = "proxy"

// Same settings GoogleLLMClient uses for its own client; needed because we build the HTTP client ourselves.
private val GEMINI_JSON = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    explicitNulls = false
}

// Koog's convenience constructor puts the key in the URL (?key=...), so it showed up in exception messages and logcat.
// A header keeps it out of URLs. Without the proxy (see server/) it still ships in the app.
internal fun geminiClient(apiKey: String, baseClient: HttpClient = HttpClient(), baseUrl: String = GEMINI_URL) =
    GoogleLLMClient(
        settings = GoogleClientSettings(baseUrl = baseUrl, timeoutConfig = MODEL_TIMEOUTS),
        httpClient = KtorKoogHttpClient.Factory(baseClient).create(
            clientName = "GoogleLLMClient",
            baseUrl = baseUrl,
            headers = mapOf("x-goog-api-key" to apiKey),
            requestTimeoutMillis = MODEL_TIMEOUTS.requestTimeoutMillis,
            connectTimeoutMillis = MODEL_TIMEOUTS.connectTimeoutMillis,
            socketTimeoutMillis = MODEL_TIMEOUTS.socketTimeoutMillis,
            json = GEMINI_JSON,
        ),
    )

// Not in Koog's model list. The provider is OpenAI because that's the client that handles them.
private fun groqModel(id: String) = LLModel(
    provider = LLMProvider.OpenAI,
    id = id,
    capabilities = listOf(
        LLMCapability.Completion,
        LLMCapability.Tools,
        LLMCapability.ToolChoice,
        LLMCapability.Temperature,
        LLMCapability.OpenAIEndpoint.Completions,
    ),
    contextLength = 131_072,
)

// Groq's limits are per model, so the smaller one still works when the first has used up its quota.
internal val GROQ_MODEL = groqModel("openai/gpt-oss-120b")
internal val GROQ_BACKUP_MODEL = groqModel("openai/gpt-oss-20b")

// Groq speaks the OpenAI API, so Koog's OpenAI client works with another base URL.
// It already sends the key in a header.
internal fun groqClient(apiKey: String, baseClient: HttpClient = HttpClient(), baseUrl: String = GROQ_URL) =
    OpenAILLMClient(
        apiKey = apiKey,
        settings = OpenAIClientSettings(baseUrl = baseUrl, timeoutConfig = MODEL_TIMEOUTS),
        httpClientFactory = KtorKoogHttpClient.Factory(baseClient),
    )

val aiModule = module {
    single { MultiverseTools(get(), get(), get(), get(), get()) }
    single<AiAssistant> {
        val tools = multiverseToolRegistry(get())
        val proxy = BuildKonfig.AI_PROXY_URL
        val base = get<HttpClient>(BaseHttpClient)
        // A Cloud Run server that scaled to zero takes a few seconds to start, so the chat wakes it on opening.
        // Failures are ignored: the real request reports problems properly.
        val warmUp: suspend () -> Unit = if (proxy.isBlank()) {
            {}
        } else {
            {
                runCatching { withTimeoutOrNull(WARM_UP_TIMEOUT) { base.get("$proxy/health") } }
                    .onFailure { if (it is CancellationException) throw it }
            }
        }
        val gemini = when {
            proxy.isNotBlank() -> geminiClient(PROXY_KEY, base, "$proxy/gemini")
            BuildKonfig.GEMINI_API_KEY.isNotBlank() -> geminiClient(BuildKonfig.GEMINI_API_KEY, base)
            else -> null
        }
        val groq = when {
            proxy.isNotBlank() -> groqClient(PROXY_KEY, base, "$proxy/groq")
            BuildKonfig.GROQ_API_KEY.isNotBlank() -> groqClient(BuildKonfig.GROQ_API_KEY, base)
            else -> null
        }
        // In the order they are tried. Groq goes first because Gemini is disabled on the live proxy.
        val assistants = buildList {
            groq?.let {
                add(KoogAiAssistant(MultiLLMPromptExecutor(it), GROQ_MODEL, tools, warmUp))
                add(KoogAiAssistant(MultiLLMPromptExecutor(it), GROQ_BACKUP_MODEL, tools, warmUp))
            }
            gemini?.let { add(KoogAiAssistant(MultiLLMPromptExecutor(it), GEMINI_MODEL, tools, warmUp)) }
        }
        if (assistants.isEmpty()) MissingKeyAiAssistant() else FallbackAiAssistant(assistants)
    }
}
