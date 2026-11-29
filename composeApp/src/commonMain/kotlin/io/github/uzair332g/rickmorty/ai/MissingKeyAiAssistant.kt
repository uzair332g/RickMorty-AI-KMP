package io.github.uzair332g.rickmorty.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Used when there is no proxy and no API key, so the app explains the problem instead of failing on every request.
class MissingKeyAiAssistant : AiAssistant {
    override fun ask(question: String, history: List<ChatTurn>): Flow<AssistantEvent> =
        flowOf(AssistantEvent.Failed(AssistantError.MissingKey))
}
