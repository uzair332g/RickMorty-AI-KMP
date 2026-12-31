package io.github.uzair332g.rickmorty.ai

import kotlinx.coroutines.flow.Flow

interface AiAssistant {
    fun ask(question: String, history: List<ChatTurn> = emptyList()): Flow<AssistantEvent>

    // Called when the chat opens, so a server that scaled to zero is awake before the first question.
    suspend fun warmUp() {}
}

data class ChatTurn(val question: String, val answer: String)

sealed interface AssistantEvent {
    data class ToolCalled(val tool: String) : AssistantEvent

    // The previous model failed and the next one starts the question again, so earlier progress no longer applies.
    data object SwitchedModel : AssistantEvent
    data class Answer(val text: String, val references: List<EntityReference> = emptyList()) : AssistantEvent
    data class Failed(val error: AssistantError) : AssistantEvent
}

enum class AssistantError { MissingKey, InvalidKey, QuotaExceeded, TooManySteps, ServiceUnavailable, Timeout, Network }
