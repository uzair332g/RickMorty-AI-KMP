package io.github.uzair332g.rickmorty.presentation.viewmodel

import io.github.uzair332g.rickmorty.ai.AssistantError
import io.github.uzair332g.rickmorty.ai.AssistantEvent
import io.github.uzair332g.rickmorty.ai.ChatTurn
import io.github.uzair332g.rickmorty.ai.EntityReference
import io.github.uzair332g.rickmorty.fakes.FakeAiAssistant
import io.github.uzair332g.rickmorty.presentation.model.ChatMessage
import io.github.uzair332g.rickmorty.presentation.model.ChatUiState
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
        assistant.events =
            listOf(
                AssistantEvent.ToolCalled("search_characters"),
                AssistantEvent.Answer("Rick Sanchez is alive.", listOf(rick)),
            )
        assistant.gate = CompletableDeferred()
        val viewModel = ChatViewModel(assistant)

        viewModel.send("  Is Rick alive?  ")
        runCurrent()
        assertEquals(
            ChatUiState(
                listOf(ChatMessage.User("Is Rick alive?")),
                isThinking = true,
                currentTool = "search_characters",
            ),
            viewModel.uiState.value,
        )

        assistant.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(
            ChatUiState(
                listOf(
                    ChatMessage.User("Is Rick alive?"),
                    ChatMessage.Assistant("Rick Sanchez is alive.", listOf(rick)),
                ),
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun wakesTheAssistantWhenTheChatOpensAndClearsProgressWhenTheModelChanges() = runTest {
        assistant.events = listOf(AssistantEvent.ToolCalled("search_characters"), AssistantEvent.SwitchedModel)
        assistant.gate = CompletableDeferred()
        val viewModel = ChatViewModel(assistant)
        runCurrent()
        assertEquals(1, assistant.warmUps)

        viewModel.send("Is Rick alive?")
        runCurrent()

        assertEquals(null, viewModel.uiState.value.currentTool)
        assertEquals(true, viewModel.uiState.value.isThinking)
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
            viewModel.uiState.value.messages,
        )
    }
}
