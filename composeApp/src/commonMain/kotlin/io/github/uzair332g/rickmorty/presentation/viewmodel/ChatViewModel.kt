package io.github.uzair332g.rickmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.uzair332g.rickmorty.ai.AiAssistant
import io.github.uzair332g.rickmorty.ai.AssistantEvent
import io.github.uzair332g.rickmorty.ai.ChatTurn
import io.github.uzair332g.rickmorty.presentation.model.ChatMessage
import io.github.uzair332g.rickmorty.presentation.model.ChatUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(private val assistant: AiAssistant) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    // Only answered turns are sent as context; failed questions are left out.
    private val history = mutableListOf<ChatTurn>()

    private var askJob: Job? = null

    init {
        viewModelScope.launch { assistant.warmUp() }
    }

    fun send(question: String) {
        val text = question.trim()
        if (text.isEmpty() || _uiState.value.isThinking) return

        _uiState.update { it.copy(messages = it.messages + ChatMessage.User(text), isThinking = true) }
        ask(text)
    }

    // Retries only the latest message, so the new answer appears right under its question.
    fun retry() {
        val failed = _uiState.value.messages.lastOrNull() as? ChatMessage.Error ?: return
        if (_uiState.value.isThinking) return

        _uiState.update { it.copy(messages = it.messages.dropLast(1), isThinking = true) }
        ask(failed.question)
    }

    private fun ask(text: String) {
        askJob = viewModelScope.launch {
            assistant.ask(text, history.toList()).collect { event ->
                when (event) {
                    is AssistantEvent.ToolCalled -> _uiState.update { it.copy(currentTool = event.tool) }

                    AssistantEvent.SwitchedModel -> _uiState.update { it.copy(currentTool = null) }

                    is AssistantEvent.Answer -> {
                        history += ChatTurn(text, event.text)
                        finish(ChatMessage.Assistant(event.text, event.references))
                    }

                    is AssistantEvent.Failed -> finish(ChatMessage.Error(event.error, text))
                }
            }
        }
    }

    // Cancelling the job also cancels the agent and its pending model call. The question stays out of history.
    fun stop() {
        askJob?.cancel()
        askJob = null
        _uiState.update { it.copy(isThinking = false, currentTool = null) }
    }

    private fun finish(message: ChatMessage) {
        _uiState.update { it.copy(messages = it.messages + message, isThinking = false, currentTool = null) }
    }
}
