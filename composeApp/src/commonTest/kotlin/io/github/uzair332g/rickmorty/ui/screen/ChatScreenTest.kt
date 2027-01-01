package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import io.github.uzair332g.rickmorty.ai.AssistantError
import io.github.uzair332g.rickmorty.ai.AssistantEvent
import io.github.uzair332g.rickmorty.ai.EntityReference
import io.github.uzair332g.rickmorty.fakes.FakeAiAssistant
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.button_try_again
import io.github.uzair332g.rickmorty.generated.resources.chat_error_network
import io.github.uzair332g.rickmorty.generated.resources.chat_send
import io.github.uzair332g.rickmorty.generated.resources.chat_stop
import io.github.uzair332g.rickmorty.generated.resources.chat_suggestion_dead_ricks
import io.github.uzair332g.rickmorty.generated.resources.chat_tool_characters
import io.github.uzair332g.rickmorty.generated.resources.privacy_note
import io.github.uzair332g.rickmorty.generated.resources.privacy_ok
import io.github.uzair332g.rickmorty.generated.resources.privacy_title
import io.github.uzair332g.rickmorty.presentation.viewmodel.ChatViewModel
import io.github.uzair332g.rickmorty.ui.UiTest
import io.github.uzair332g.rickmorty.ui.setAppContent
import kotlinx.coroutines.CompletableDeferred
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ChatScreenTest : UiTest() {

    private val answer = listOf(
        AssistantEvent.ToolCalled("search_characters"),
        AssistantEvent.Answer(
            text = "Alien Rick died in the pilot.",
            references = listOf(
                EntityReference.Character(id = 15, name = "Alien Rick"),
                EntityReference.Episode(id = 1, name = "Pilot", code = "S01E01"),
            ),
        ),
    )
    private val assistant = FakeAiAssistant().apply { events = answer }

    private var clickedCharacterId: Int? = null
    private var clickedEpisodeId: Int? = null

    private fun ComposeUiTest.showScreen() {
        val viewModel = ChatViewModel(assistant)
        setAppContent {
            ChatScreen(
                onNavigateBack = {},
                onCharacterClick = { clickedCharacterId = it },
                onEpisodeClick = { clickedEpisodeId = it },
                viewModel = viewModel,
            )
        }
    }

    @Test
    fun suggestionAsksItsQuestion() = runComposeUiTest {
        showScreen()
        val suggestion = getString(Res.string.chat_suggestion_dead_ricks)

        onNodeWithText(suggestion).performClick()

        assertEquals(suggestion, assistant.requests.single().first)
        onNodeWithText("Alien Rick died in the pilot.").assertIsDisplayed()
    }

    @Test
    fun typedQuestionIsSent() = runComposeUiTest {
        showScreen()
        val send = onNodeWithContentDescription(getString(Res.string.chat_send))
        send.assertIsNotEnabled()

        onNode(hasSetTextAction()).performTextInput("Who is Birdperson?")
        send.performClick()

        assertEquals("Who is Birdperson?", assistant.requests.single().first)
        onNodeWithText("Who is Birdperson?").assertIsDisplayed()
        onNodeWithText("Alien Rick died in the pilot.").assertIsDisplayed()
    }

    @Test
    fun answerLinksOpenCharacterAndEpisode() = runComposeUiTest {
        showScreen()
        onNodeWithText(getString(Res.string.chat_suggestion_dead_ricks)).performClick()

        onNodeWithText("Alien Rick").performClick()
        onNodeWithText("S01E01 · Pilot").performClick()

        assertEquals(15, clickedCharacterId)
        assertEquals(1, clickedEpisodeId)
    }

    @Test
    fun stopCancelsTheQuestion() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        assistant.gate = gate
        showScreen()
        onNodeWithText(getString(Res.string.chat_suggestion_dead_ricks)).performClick()
        onNodeWithText(getString(Res.string.chat_tool_characters)).assertIsDisplayed()

        onNodeWithContentDescription(getString(Res.string.chat_stop)).performClick()
        gate.complete(Unit)

        onNodeWithContentDescription(getString(Res.string.chat_send)).assertIsDisplayed()
        onNodeWithText("Alien Rick died in the pilot.").assertDoesNotExist()
    }

    @Test
    fun tryAgainAfterANetworkErrorAsksAgain() = runComposeUiTest {
        assistant.events = listOf(AssistantEvent.Failed(AssistantError.Network))
        showScreen()
        onNodeWithText(getString(Res.string.chat_suggestion_dead_ricks)).performClick()
        onNodeWithText(getString(Res.string.chat_error_network)).assertIsDisplayed()

        assistant.events = answer
        onNodeWithText(getString(Res.string.button_try_again)).performClick()

        assertEquals(2, assistant.requests.size)
        onNodeWithText("Alien Rick died in the pilot.").assertIsDisplayed()
    }

    @Test
    fun privacyNoteExplainsWhereQuestionsGo() = runComposeUiTest {
        showScreen()
        val title = getString(Res.string.privacy_title)

        onNodeWithText(getString(Res.string.privacy_note)).performClick()
        onNodeWithText(title).assertIsDisplayed()

        onNodeWithText(getString(Res.string.privacy_ok)).performClick()
        onNodeWithText(title).assertDoesNotExist()
    }
}
