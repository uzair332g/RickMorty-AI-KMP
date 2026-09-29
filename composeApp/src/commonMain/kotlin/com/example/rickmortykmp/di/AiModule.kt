package com.example.rickmortykmp.di

import ai.koog.http.client.ktor.KtorKoogHttpClient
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

// Koog 1.4.0 predates Gemini 3.8 Flash, so reuse the 3.7 Flash definition with the new ID.
private val GEMINI_MODEL = GoogleModels.Gemini3_7Flash.copy(id = "gemini-3.8-flash")

val aiModule = module {
    single { MultiverseTools(get(), get(), get(), get(), get()) }
    single<AiAssistant> {
        val apiKey = BuildKonfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            MissingKeyAiAssistant()
        } else {
            val gemini = GoogleLLMClient(apiKey = apiKey, httpClientFactory = KtorKoogHttpClient.Factory())
            KoogAiAssistant(
                executor = MultiLLMPromptExecutor(mapOf(LLMProvider.Google to gemini)),
                model = GEMINI_MODEL,
                toolRegistry = multiverseToolRegistry(get())
            )
        }
    }
}
