package io.github.uzair332g.rickmorty.presentation.model

import io.github.uzair332g.rickmorty.ai.AssistantError
import io.github.uzair332g.rickmorty.ai.EntityReference

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isThinking: Boolean = false,
    val currentTool: String? = null,
)

sealed interface ChatMessage {
    data class User(val text: String) : ChatMessage
    data class Assistant(val text: String, val references: List<EntityReference> = emptyList()) : ChatMessage
    data class Error(val error: AssistantError, val question: String) : ChatMessage
}
