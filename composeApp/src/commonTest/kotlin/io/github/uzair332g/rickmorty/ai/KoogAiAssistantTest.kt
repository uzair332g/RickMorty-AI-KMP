package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.core.tools.ToolDescriptor
import ai.koog.agents.testing.tools.getMockExecutor
import ai.koog.prompt.Prompt
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.message.Message
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetCharactersByIdsUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchLocationsUseCase
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.FakeLocationRepository
import io.github.uzair332g.rickmorty.fakes.testCharacter
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KoogAiAssistantTest {

    private val characterRepository = FakeCharacterRepository()
    private val tools = MultiverseTools(
        SearchCharactersUseCase(characterRepository),
        GetCharacterDetailUseCase(characterRepository),
        GetCharactersByIdsUseCase(characterRepository),
        SearchLocationsUseCase(FakeLocationRepository()),
        SearchEpisodesUseCase(FakeEpisodeRepository()),
    )

    private val testModel = LLModel(LLMProvider.Google, "test-model", listOf(LLMCapability.Tools))

    // A model that answers in plain text instead of calling give_answer still gets links, by name.
    @Test
    fun askRunsToolCalledByModelThenEmitsPlainAnswer() = runTest {
        characterRepository.searchResult =
            Result.success(CharacterPage(listOf(testCharacter(1)), totalCount = 1, nextPage = null))
        val executor = getMockExecutor {
            mockLLMToolCall(SearchCharactersTool(tools), SearchCharactersTool.Args(status = "dead")) onRequestEquals
                "Who is dead?"
            mockLLMAnswer("**Character 1** is dead.") onRequestContains "\"name\":\"Character 1\""
        }
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        val events = assistant.ask("Who is dead?").toList()

        assertEquals(
            listOf(
                AssistantEvent.ToolCalled("search_characters"),
                AssistantEvent.Answer("Character 1 is dead.", listOf(EntityReference.Character(1, "Character 1"))),
            ),
            events,
        )
        assertEquals(CharacterStatus.Dead, characterRepository.searchRequests.single().first.status)
    }

    @Test
    fun giveAnswerLinksOnlyTheIdsThatToolsReturned() = runTest {
        characterRepository.searchResult =
            Result.success(CharacterPage(listOf(testCharacter(1)), totalCount = 1, nextPage = null))
        val executor = getMockExecutor {
            mockLLMToolCall(SearchCharactersTool(tools), SearchCharactersTool.Args(status = "dead")) onRequestEquals
                "Who is dead?"
            // The text doesn't name the character, so the link can only come from the ID. 99 was never looked up.
            mockLLMToolCall(
                GiveAnswerTool,
                GiveAnswerTool.Args("Only one of them is dead.", characterIds = listOf(1, 99), episodeIds = listOf(7)),
            ) onRequestContains "\"name\":\"Character 1\""
        }
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        val events = assistant.ask("Who is dead?").toList()

        assertEquals(
            listOf(
                AssistantEvent.ToolCalled("search_characters"),
                AssistantEvent.Answer("Only one of them is dead.", listOf(EntityReference.Character(1, "Character 1"))),
            ),
            events,
        )
    }

    @Test
    fun answerBeforeAnyLookupIsSentBackSoTheModelLooksItUp() = runTest {
        characterRepository.searchResult =
            Result.success(CharacterPage(listOf(testCharacter(1)), totalCount = 1, nextPage = null))
        val executor = getMockExecutor {
            mockLLMToolCall(GiveAnswerTool, GiveAnswerTool.Args("From memory: nobody.")) onRequestEquals "Who is dead?"
            mockLLMToolCall(SearchCharactersTool(tools), SearchCharactersTool.Args(status = "dead")) onRequestEquals
                LOOK_UP_FIRST
            mockLLMToolCall(
                GiveAnswerTool,
                GiveAnswerTool.Args("Character 1 is dead.", characterIds = listOf(1)),
            ) onRequestContains "\"name\":\"Character 1\""
        }
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        assertEquals(
            listOf(
                AssistantEvent.ToolCalled("search_characters"),
                AssistantEvent.Answer("Character 1 is dead.", listOf(EntityReference.Character(1, "Character 1"))),
            ),
            assistant.ask("Who is dead?").toList(),
        )
    }

    // A greeting needs no lookup, so the model is reminded once and can then repeat its answer.
    @Test
    fun smallTalkIsAnsweredAfterOneReminder() = runTest {
        val executor = RecordingExecutor(
            getMockExecutor {
                mockLLMToolCall(GiveAnswerTool, GiveAnswerTool.Args("Hello!")) onRequestEquals "Hi"
                mockLLMToolCall(GiveAnswerTool, GiveAnswerTool.Args("Hello!")) onRequestEquals LOOK_UP_FIRST
            },
        )
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        assertEquals(listOf<AssistantEvent>(AssistantEvent.Answer("Hello!")), assistant.ask("Hi").toList())
        assertEquals(2, executor.prompts.size)
    }

    @Test
    fun plainTextBeforeAnyLookupIsSentBackOnceToo() = runTest {
        val executor = RecordingExecutor(
            getMockExecutor {
                mockLLMAnswer("Hey.") onRequestEquals "Hi"
                mockLLMAnswer("Hello!") onRequestEquals LOOK_UP_FIRST
            },
        )
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        assertEquals(listOf<AssistantEvent>(AssistantEvent.Answer("Hello!")), assistant.ask("Hi").toList())
        assertEquals(2, executor.prompts.size)
    }

    @Test
    fun sendsEarlierTurnsAsSeparateMessages() = runTest {
        val executor = RecordingExecutor(
            getMockExecutor {
                mockLLMToolCall(GiveAnswerTool, GiveAnswerTool.Args("Yes, he is.")) onRequestEquals "Is he alive?"
                mockLLMToolCall(GiveAnswerTool, GiveAnswerTool.Args("Yes, he is.")) onRequestEquals LOOK_UP_FIRST
            },
        )
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        assistant.ask("Is he alive?", listOf(ChatTurn("Who is Rick?", "Rick is a scientist."))).toList()

        val messages = executor.prompts.first().messages
        assertEquals(
            listOf(
                Message.User::class to "Who is Rick?",
                Message.Assistant::class to "Rick is a scientist.",
                Message.User::class to "Is he alive?",
            ),
            messages.filter { it !is Message.System }.map { it::class to it.textContent() },
        )
    }

    private class RecordingExecutor(private val delegate: PromptExecutor) : PromptExecutor() {
        val prompts = mutableListOf<Prompt>()

        override suspend fun execute(prompt: Prompt, model: LLModel, tools: List<ToolDescriptor>): Message.Assistant {
            prompts += prompt
            return delegate.execute(prompt, model, tools)
        }

        override fun executeStreaming(prompt: Prompt, model: LLModel, tools: List<ToolDescriptor>) =
            delegate.executeStreaming(prompt, model, tools)

        override suspend fun moderate(prompt: Prompt, model: LLModel) = delegate.moderate(prompt, model)

        override fun close() = delegate.close()
    }
}
