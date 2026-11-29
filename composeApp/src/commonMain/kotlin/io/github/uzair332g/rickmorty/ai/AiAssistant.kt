package io.github.uzair332g.rickmorty.ai

import kotlinx.coroutines.flow.Flow

interface AiAssistant {
    fun ask(question: String, history: List<ChatTurn> = emptyList()): Flow<AssistantEvent>
}

data class ChatTurn(val question: String, val answer: String)

sealed interface AssistantEvent {
    data class ToolCalled(val tool: String) : AssistantEvent
    data class Answer(val text: String, val references: List<EntityReference> = emptyList()) : AssistantEvent
    data class Failed(val error: AssistantError) : AssistantEvent
}

enum class AssistantError { MissingKey, InvalidKey, QuotaExceeded, TooManySteps, ServiceUnavailable, Timeout, Network }
