package io.github.uzair332g.rickmorty.ai

import io.github.uzair332g.rickmorty.fakes.FakeAiAssistant
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FallbackAiAssistantTest {

    private val first = FakeAiAssistant()
    private val second = FakeAiAssistant()
    private val assistant = FallbackAiAssistant(listOf(first, second))
    private val answer = AssistantEvent.Answer("Rick is alive.")

    @Test
    fun doesNotAskSecondWhenFirstAnswers() = runTest {
        first.events = listOf(AssistantEvent.ToolCalled("search_characters"), answer)

        assertEquals(first.events, assistant.ask("Is Rick alive?").toList())
        assertTrue(second.requests.isEmpty())
    }

    @Test
    fun switchesOnProviderProblemsAndReplacesTheFirstFailureWithASwitch() = runTest {
        val history = listOf(ChatTurn("Hi", "Hello"))
        second.events = listOf(answer)

        for (error in listOf(AssistantError.QuotaExceeded, AssistantError.ServiceUnavailable, AssistantError.Timeout)) {
            first.events = listOf(AssistantEvent.ToolCalled("get_character"), AssistantEvent.Failed(error))

            assertEquals(
                listOf(AssistantEvent.ToolCalled("get_character"), AssistantEvent.SwitchedModel, answer),
                assistant.ask("Is Rick alive?", history).toList(),
                "$error",
            )
            assertEquals("Is Rick alive?" to history, second.requests.last())
        }
    }

    @Test
    fun doesNotSwitchOnOtherErrors() = runTest {
        val switching = setOf(AssistantError.QuotaExceeded, AssistantError.ServiceUnavailable, AssistantError.Timeout)
        for (error in AssistantError.entries - switching) {
            first.events = listOf(AssistantEvent.Failed(error))

            assertEquals(listOf<AssistantEvent>(AssistantEvent.Failed(error)), assistant.ask("Hi").toList())
        }
        assertTrue(second.requests.isEmpty())
    }

    @Test
    fun reportsLastErrorWhenAllFail() = runTest {
        first.events = listOf(AssistantEvent.Failed(AssistantError.QuotaExceeded))
        second.events = listOf(AssistantEvent.Failed(AssistantError.Timeout))

        assertEquals(
            listOf(AssistantEvent.SwitchedModel, AssistantEvent.Failed(AssistantError.Timeout)),
            assistant.ask("Hi").toList(),
        )
    }

    // The live setup: both Groq models are tried first, and the proxy answers 503 for Gemini because it has no key.
    @Test
    fun unavailableProviderDoesNotHideAMoreSpecificError() = runTest {
        for (error in listOf(AssistantError.QuotaExceeded, AssistantError.Timeout)) {
            assertEquals(error, reportedError(error, error, AssistantError.ServiceUnavailable))
            assertEquals(error, reportedError(AssistantError.ServiceUnavailable, error))
        }
        assertEquals(
            AssistantError.ServiceUnavailable,
            reportedError(AssistantError.ServiceUnavailable, AssistantError.ServiceUnavailable),
        )
    }

    private suspend fun reportedError(vararg errors: AssistantError): AssistantError {
        val failing = errors.map { error ->
            FakeAiAssistant().apply { events = listOf(AssistantEvent.Failed(error)) }
        }
        val events = FallbackAiAssistant(failing).ask("Hi").toList()
        return events.filterIsInstance<AssistantEvent.Failed>().single().error
    }
}
