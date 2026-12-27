package io.github.uzair332g.rickmorty.ai

import ai.koog.agents.testing.tools.getMockExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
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
}
