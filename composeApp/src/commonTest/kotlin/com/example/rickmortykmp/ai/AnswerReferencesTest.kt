package com.example.rickmortykmp.ai

import com.example.rickmortykmp.ai.EntityReference.Character
import com.example.rickmortykmp.ai.EntityReference.Episode
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.GetCharactersByIdsUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import com.example.rickmortykmp.domain.usecase.SearchEpisodesUseCase
import com.example.rickmortykmp.domain.usecase.SearchLocationsUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.FakeLocationRepository
import com.example.rickmortykmp.fakes.testCharacter
import com.example.rickmortykmp.fakes.testEpisode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AnswerReferencesTest {

    private val rick = Character(1, "Rick Sanchez")
    private val evilMorty = Character(118, "Evil Morty")
    private val morty = Character(2, "Morty")
    private val pilot = Episode(1, "Pilot", "S01E01")

    @Test
    fun linksOnlySeenEntitiesMentionedInTheAnswerInMentionOrder() {
        val references = referencesIn(
            answer = "In s01e01 Rick Sanchez meets Birdperson. RICK SANCHEZ again.",
            seen = listOf(evilMorty, rick, pilot, rick)
        )

        assertEquals(listOf(pilot, rick), references)
    }

    @Test
    fun longerNameWinsAndPartialWordsDoNotMatch() {
        val references = referencesIn("Evil Morty is not Mortyverse.", listOf(morty, evilMorty))

        assertEquals(listOf(evilMorty), references)
    }

    @Test
    fun nameSharedByDifferentEntitiesIsNotLinked() {
        val references = referencesIn("Rick Sanchez and Pilot.", listOf(rick, Character(15, "Rick Sanchez"), pilot))

        assertEquals(listOf(pilot), references)
    }

    @Test
    fun readsCharactersAndEpisodesFromToolResults() = runTest {
        val characterRepository = FakeCharacterRepository()
        val episodeRepository = FakeEpisodeRepository()
        val tools = MultiverseTools(
            SearchCharactersUseCase(characterRepository),
            GetCharacterDetailUseCase(characterRepository),
            GetCharactersByIdsUseCase(characterRepository),
            SearchLocationsUseCase(FakeLocationRepository()),
            SearchEpisodesUseCase(episodeRepository)
        )
        characterRepository.searchResult = Result.success(CharacterPage(listOf(testCharacter(7)), nextPage = null))
        episodeRepository.searchResult = Result.success(listOf(testEpisode(3, "S01E03")))

        assertEquals(listOf(Character(7, "Character 7")), entitiesInToolResult(tools.searchCharacters(name = "x")))
        assertEquals(listOf(Episode(3, "Episode 3", "S01E03")), entitiesInToolResult(tools.searchEpisodes(code = "S01")))
        assertEquals(emptyList(), entitiesInToolResult(tools.searchCharacters(status = "zombie")))
    }
}
