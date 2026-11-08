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
import org.koin.dsl.module

private val GEMINI_MODEL = GoogleModels.Gemini3_5FlashLite

// Koog waits 15 minutes by default, so a stalled Gemini call looked like endless "thinking".
// These limits apply to each model call, not the whole answer.
private val GEMINI_TIMEOUTS = ConnectionTimeoutConfig(
    requestTimeoutMillis = 60_000,
    connectTimeoutMillis = 15_000,
    socketTimeoutMillis = 30_000
)

val aiModule = module {
    single { MultiverseTools(get(), get(), get(), get(), get()) }
    single<AiAssistant> {
        val apiKey = BuildKonfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            MissingKeyAiAssistant()
        } else {
            val gemini = GoogleLLMClient(
                apiKey = apiKey,
                settings = GoogleClientSettings(timeoutConfig = GEMINI_TIMEOUTS),
                httpClientFactory = KtorKoogHttpClient.Factory()
            )
            KoogAiAssistant(
                executor = MultiLLMPromptExecutor(mapOf(LLMProvider.Google to gemini)),
                model = GEMINI_MODEL,
                toolRegistry = multiverseToolRegistry(get())
            )
        }
    }
}
