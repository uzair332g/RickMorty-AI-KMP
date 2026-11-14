package com.example.rickmortykmp.di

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
import com.example.rickmortykmp.BuildKonfig
import com.example.rickmortykmp.ai.AiAssistant
import com.example.rickmortykmp.ai.FallbackAiAssistant
import com.example.rickmortykmp.ai.KoogAiAssistant
import com.example.rickmortykmp.ai.MissingKeyAiAssistant
import com.example.rickmortykmp.ai.MultiverseTools
import com.example.rickmortykmp.ai.multiverseToolRegistry
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import kotlin.let
import kotlin.text.isNotBlank

private val GEMINI_MODEL = GoogleModels.Gemini3_5FlashLite

// Koog waits 15 minutes by default, so a stalled model call looked like endless "thinking".
// These limits apply to each model call, not the whole answer.
private val MODEL_TIMEOUTS = ConnectionTimeoutConfig(
    requestTimeoutMillis = 60_000,
    connectTimeoutMillis = 15_000,
    socketTimeoutMillis = 30_000
)

private val GEMINI_SETTINGS = GoogleClientSettings(timeoutConfig = MODEL_TIMEOUTS)

// Same settings GoogleLLMClient uses for its own client; needed because we build the HTTP client ourselves.
private val GEMINI_JSON = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
    explicitNulls = false
}

// Koog's convenience constructor puts the key in the URL (?key=...), so it showed up in exception messages and logcat.
// A header keeps it out of URLs. It still ships in the app; the backend proxy is the real fix.
internal fun geminiClient(apiKey: String, baseClient: HttpClient = HttpClient()) = GoogleLLMClient(
    settings = GEMINI_SETTINGS,
    httpClient = KtorKoogHttpClient.Factory(baseClient).create(
        clientName = "GoogleLLMClient",
        baseUrl = GEMINI_SETTINGS.baseUrl,
        headers = mapOf("x-goog-api-key" to apiKey),
        requestTimeoutMillis = MODEL_TIMEOUTS.requestTimeoutMillis,
        connectTimeoutMillis = MODEL_TIMEOUTS.connectTimeoutMillis,
        socketTimeoutMillis = MODEL_TIMEOUTS.socketTimeoutMillis,
        json = GEMINI_JSON
    )
)

// Groq speaks the OpenAI API, so Koog's OpenAI client works with another base URL. It already sends the key in a header.
private val GROQ_SETTINGS = OpenAIClientSettings(
    baseUrl = "https://api.groq.com/openai",
    timeoutConfig = MODEL_TIMEOUTS
)

// Not in Koog's model list. The provider is OpenAI because that's the client that handles it.
internal val GROQ_MODEL = LLModel(
    provider = LLMProvider.OpenAI,
    id = "openai/gpt-oss-120b",
    capabilities = listOf(
        LLMCapability.Completion,
        LLMCapability.Tools,
        LLMCapability.ToolChoice,
        LLMCapability.Temperature,
        LLMCapability.OpenAIEndpoint.Completions
    ),
    contextLength = 131_072
)

internal fun groqClient(apiKey: String, baseClient: HttpClient = HttpClient()) = OpenAILLMClient(
    apiKey = apiKey,
    settings = GROQ_SETTINGS,
    httpClientFactory = KtorKoogHttpClient.Factory(baseClient)
)

val aiModule = module {
    single { MultiverseTools(get(), get(), get(), get(), get()) }
    single<AiAssistant> {
        val tools = multiverseToolRegistry(get())
        // In the order they are tried. A provider without a key is left out.
        val assistants = buildList {
            BuildKonfig.GEMINI_API_KEY.takeIf { it.isNotBlank() }?.let { key ->
                add(KoogAiAssistant(MultiLLMPromptExecutor(geminiClient(key)), GEMINI_MODEL, tools))
            }
            BuildKonfig.GROQ_API_KEY.takeIf { it.isNotBlank() }?.let { key ->
                add(KoogAiAssistant(MultiLLMPromptExecutor(groqClient(key)), GROQ_MODEL, tools))
            }
        }
        if (assistants.isEmpty()) MissingKeyAiAssistant() else FallbackAiAssistant(assistants)
    }
}
