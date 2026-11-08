package com.example.rickmortykmp.presentation.viewmodel

import com.example.rickmortykmp.ai.AssistantError
import com.example.rickmortykmp.ai.AssistantEvent
import com.example.rickmortykmp.ai.ChatTurn
import com.example.rickmortykmp.ai.EntityReference
import com.example.rickmortykmp.fakes.FakeAiAssistant
import com.example.rickmortykmp.presentation.model.ChatMessage
import com.example.rickmortykmp.presentation.model.ChatUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val assistant = FakeAiAssistant()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun sendShowsThinkingWithToolThenAnswer() = runTest {
        val rick = EntityReference.Character(1, "Rick Sanchez")
        assistant.events = listOf(AssistantEvent.ToolCalled("search_characters"), AssistantEvent.Answer("Rick Sanchez is alive.", listOf(rick)))
        assistant.gate = CompletableDeferred()
        val viewModel = ChatViewModel(assistant)

        viewModel.send("  Is Rick alive?  ")
        runCurrent()
        assertEquals(
            ChatUiState(listOf(ChatMessage.User("Is Rick alive?")), isThinking = true, currentTool = "search_characters"),
            viewModel.uiState.value
        )

        assistant.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(
            ChatUiState(listOf(ChatMessage.User("Is Rick alive?"), ChatMessage.Assistant("Rick Sanchez is alive.", listOf(rick)))),
            viewModel.uiState.value
        )
    }

    @Test
    fun onlyAnsweredTurnsAreSentAsHistory() = runTest {
        val viewModel = ChatViewModel(assistant)
        assistant.events = listOf(AssistantEvent.Answer("Yes."))
        viewModel.send("Is Rick alive?")
        advanceUntilIdle()
        assistant.events = listOf(AssistantEvent.Failed(AssistantError.Network))
        viewModel.send("And Morty?")
        advanceUntilIdle()

        viewModel.send("And Summer?")
        advanceUntilIdle()

        assertEquals(listOf(ChatTurn("Is Rick alive?", "Yes.")), assistant.requests.last().second)
        assertEquals(ChatMessage.Error(AssistantError.Network, "And Morty?"), viewModel.uiState.value.messages[3])
    }

    @Test
    fun stopCancelsTheRequestSoItsAnswerIsNeverShown() = runTest {
        assistant.events = listOf(AssistantEvent.Answer("Too late."))
        assistant.gate = CompletableDeferred()
        val viewModel = ChatViewModel(assistant)
        viewModel.send("Is Rick alive?")
        runCurrent()

        viewModel.stop()
        assistant.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(ChatUiState(listOf(ChatMessage.User("Is Rick alive?"))), viewModel.uiState.value)
    }

    @Test
    fun retryReplacesErrorWithAnswerToSameQuestion() = runTest {
        val viewModel = ChatViewModel(assistant)
        assistant.events = listOf(AssistantEvent.Failed(AssistantError.Network))
        viewModel.send("Is Rick alive?")
        advanceUntilIdle()

        assistant.events = listOf(AssistantEvent.Answer("Yes."))
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(listOf("Is Rick alive?", "Is Rick alive?"), assistant.requests.map { it.first })
        assertEquals(
            listOf(ChatMessage.User("Is Rick alive?"), ChatMessage.Assistant("Yes.")),
            viewModel.uiState.value.messages
        )
    }
}
