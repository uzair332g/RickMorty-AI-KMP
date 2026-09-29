package com.example.rickmortykmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortykmp.ai.AiAssistant
import com.example.rickmortykmp.ai.AssistantEvent
import com.example.rickmortykmp.ai.ChatTurn
import com.example.rickmortykmp.presentation.model.ChatMessage
import com.example.rickmortykmp.presentation.model.ChatUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val assistant: AiAssistant
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    // Only answered turns are sent as context; failed questions are left out.
    private val history = mutableListOf<ChatTurn>()

    fun send(question: String) {
        val text = question.trim()
        if (text.isEmpty() || _uiState.value.isThinking) return

        _uiState.update { it.copy(messages = it.messages + ChatMessage.User(text), isThinking = true) }

        viewModelScope.launch {
            assistant.ask(text, history.toList()).collect { event ->
                when (event) {
                    is AssistantEvent.ToolCalled -> _uiState.update { it.copy(currentTool = event.tool) }
                    is AssistantEvent.Answer -> {
                        history += ChatTurn(text, event.text)
                        finish(ChatMessage.Assistant(event.text))
                    }
                    is AssistantEvent.Failed -> finish(ChatMessage.Error(event.message))
                }
            }
        }
    }

    private fun finish(message: ChatMessage) {
        _uiState.update { it.copy(messages = it.messages + message, isThinking = false, currentTool = null) }
    }
}
