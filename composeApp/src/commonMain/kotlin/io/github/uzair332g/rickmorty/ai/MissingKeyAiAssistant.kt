package io.github.uzair332g.rickmorty.ai

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private val logger = KotlinLogging.logger {}

// Used when there is no proxy and no API key, so the app explains the problem instead of failing on every request.
class MissingKeyAiAssistant : AiAssistant {
    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> {
        logger.warn { "No AI provider: set AI_PROXY_URL, or GEMINI_API_KEY / GROQ_API_KEY in local.properties." }
        return flowOf(AssistantEvent.Failed(AssistantError.MissingKey))
    }
}
