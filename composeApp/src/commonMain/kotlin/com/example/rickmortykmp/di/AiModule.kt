package com.example.rickmortykmp.di

import ai.koog.http.client.ktor.KtorKoogHttpClient
import ai.koog.prompt.executor.clients.ConnectionTimeoutConfig
import ai.koog.prompt.executor.clients.google.GoogleClientSettings
import ai.koog.prompt.executor.clients.google.GoogleLLMClient
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import ai.koog.prompt.llm.LLMProvider
import com.example.rickmortykmp.BuildKonfig
import com.example.rickmortykmp.ai.AiAssistant
import com.example.rickmortykmp.ai.KoogAiAssistant
import com.example.rickmortykmp.ai.MissingKeyAiAssistant
import com.example.rickmortykmp.ai.MultiverseTools
import com.example.rickmortykmp.ai.multiverseToolRegistry
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module

private val GEMINI_MODEL = GoogleModels.Gemini3_5FlashLite

// Koog waits 15 minutes by default, so a stalled Gemini call looked like endless "thinking".
// These limits apply to each model call, not the whole answer.
private val GEMINI_TIMEOUTS = ConnectionTimeoutConfig(
    requestTimeoutMillis = 60_000,
    connectTimeoutMillis = 15_000,
    socketTimeoutMillis = 30_000
)

private val GEMINI_SETTINGS = GoogleClientSettings(timeoutConfig = GEMINI_TIMEOUTS)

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
        requestTimeoutMillis = GEMINI_TIMEOUTS.requestTimeoutMillis,
        connectTimeoutMillis = GEMINI_TIMEOUTS.connectTimeoutMillis,
        socketTimeoutMillis = GEMINI_TIMEOUTS.socketTimeoutMillis,
        json = GEMINI_JSON
    )
)

val aiModule = module {
    single { MultiverseTools(get(), get(), get(), get(), get()) }
    single<AiAssistant> {
        val apiKey = BuildKonfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            MissingKeyAiAssistant()
        } else {
            KoogAiAssistant(
                executor = MultiLLMPromptExecutor(mapOf(LLMProvider.Google to geminiClient(apiKey))),
                model = GEMINI_MODEL,
                toolRegistry = multiverseToolRegistry(get())
            )
        }
    }
}
