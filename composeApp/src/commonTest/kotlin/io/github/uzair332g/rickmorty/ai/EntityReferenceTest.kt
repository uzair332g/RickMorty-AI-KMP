package io.github.uzair332g.rickmorty.ai

import io.github.uzair332g.rickmorty.ai.EntityReference.Character
import io.github.uzair332g.rickmorty.ai.EntityReference.Episode
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.model.EpisodePage
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetCharactersByIdsUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchLocationsUseCase
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.FakeLocationRepository
import io.github.uzair332g.rickmorty.fakes.testCharacter
import io.github.uzair332g.rickmorty.fakes.testEpisode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class EntityReferenceTest {

    private val rick = Character(1, "Rick Sanchez")
    private val evilMorty = Character(118, "Evil Morty")
    private val morty = Character(2, "Morty")
    private val pilot = Episode(1, "Pilot", "S01E01")

    @Test
    fun linksOnlySeenEntitiesMentionedInTheAnswerInMentionOrder() {
        val references = referencesIn(
            answer = "In s01e01 Rick Sanchez meets Birdperson. RICK SANCHEZ again.",
            seen = listOf(evilMorty, rick, pilot, rick),
        )

        assertEquals(listOf(pilot, rick), references)
    }

    @Test
    fun longerNameWinsAndPartialWordsDoNotMatch() {
        val references = referencesIn("Evil Morty is not Mortyverse.", listOf(morty, evilMorty))

        assertEquals(listOf(evilMorty), references)
    }

    @Test
    fun specialHyphensAndApostrophesStillMatch() {
        val rickD99 = Character(286, "Rick D-99")
        val clone = Character(501, "Fascist Rick\u2019s Clone")

        val references = referencesIn("Rick D\u201199 and Fascist Rick's Clone.", listOf(rickD99, clone))

        assertEquals(listOf(rickD99, clone), references)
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
            SearchEpisodesUseCase(episodeRepository),
        )
        characterRepository.searchResult =
            Result.success(CharacterPage(listOf(testCharacter(7)), totalCount = 1, nextPage = null))
        episodeRepository.searchResult = Result.success(EpisodePage(listOf(testEpisode(3, "S01E03")), totalCount = 1))

        assertEquals(listOf(Character(7, "Character 7")), entitiesInToolResult(tools.searchCharacters(name = "x")))
        assertEquals(
            listOf(Episode(3, "Episode 3", "S01E03")),
            entitiesInToolResult(tools.searchEpisodes(code = "S01")),
        )
        assertEquals(emptyList(), entitiesInToolResult(tools.searchCharacters(status = "zombie")))
    }

    @Test
    fun referencesByIdKeepOnlyEntitiesThatToolsReturned() {
        val rick = EntityReference.Character(1, "Rick Sanchez")
        val pilot = EntityReference.Episode(1, "Pilot", "S01E01")
        val seen = listOf(rick, pilot, EntityReference.Character(2, "Morty Smith"))

        assertEquals(listOf(rick, pilot), referencesById(listOf(1, 1, 99), listOf(1, 42), seen))
    }
}
