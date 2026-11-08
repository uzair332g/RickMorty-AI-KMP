package com.example.rickmortykmp.ai

import ai.koog.agents.testing.tools.getMockExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.GetCharactersByIdsUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import com.example.rickmortykmp.domain.usecase.SearchEpisodesUseCase
import com.example.rickmortykmp.domain.usecase.SearchLocationsUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.FakeLocationRepository
import com.example.rickmortykmp.fakes.testCharacter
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
        SearchEpisodesUseCase(FakeEpisodeRepository())
    )

    private val testModel = LLModel(LLMProvider.Google, "test-model", listOf(LLMCapability.Tools))

    @Test
    fun askRunsToolCalledByModelThenEmitsAnswer() = runTest {
        characterRepository.searchResult = Result.success(CharacterPage(listOf(testCharacter(1)), nextPage = null))
        val executor = getMockExecutor {
            mockLLMToolCall(SearchCharactersTool(tools), SearchCharactersTool.Args(status = "dead")) onRequestEquals "Who is dead?"
            mockLLMAnswer("Character 1 is dead.") onRequestContains "\"name\":\"Character 1\""
        }
        val assistant = KoogAiAssistant(executor, testModel, multiverseToolRegistry(tools))

        val events = assistant.ask("Who is dead?").toList()

        assertEquals(
            listOf(
                AssistantEvent.ToolCalled("search_characters"),
                AssistantEvent.Answer("Character 1 is dead.", listOf(EntityReference.Character(1, "Character 1")))
            ),
            events
        )
        assertEquals(CharacterStatus.Dead, characterRepository.searchRequests.single().first.status)
    }
}
