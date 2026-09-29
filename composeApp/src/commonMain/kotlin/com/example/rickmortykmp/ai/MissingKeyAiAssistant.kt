package com.example.rickmortykmp.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Used when no Gemini API key is configured, so the app explains the problem instead of failing on every request.
class MissingKeyAiAssistant : AiAssistant {
    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> =
        flowOf(AssistantEvent.Failed("No Gemini API key. Add GEMINI_API_KEY to local.properties and rebuild."))
}
