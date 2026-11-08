package com.example.rickmortykmp.presentation.model

import com.example.rickmortykmp.ai.AssistantError
import com.example.rickmortykmp.ai.EntityReference

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isThinking: Boolean = false,
    val currentTool: String? = null
)

sealed interface ChatMessage {
    data class User(val text: String) : ChatMessage
    data class Assistant(val text: String, val references: List<EntityReference> = emptyList()) : ChatMessage
    data class Error(val error: AssistantError, val question: String) : ChatMessage
}
