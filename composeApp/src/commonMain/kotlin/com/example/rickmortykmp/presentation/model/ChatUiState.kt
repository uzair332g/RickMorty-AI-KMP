package com.example.rickmortykmp.presentation.model

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isThinking: Boolean = false,
    val currentTool: String? = null
)

sealed interface ChatMessage {
    val text: String

    data class User(override val text: String) : ChatMessage
    data class Assistant(override val text: String) : ChatMessage
    data class Error(override val text: String) : ChatMessage
}
