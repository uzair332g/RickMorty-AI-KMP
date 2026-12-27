package io.github.uzair332g.rickmorty.ai

import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.EpisodePage
import io.github.uzair332g.rickmorty.domain.model.LocationDetail
import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.model.LocationPage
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MultiverseToolsTest {

    private val repository = FakeCharacterRepository()
    private val locationRepository = FakeLocationRepository()
    private val episodeRepository = FakeEpisodeRepository()
    private val tools = MultiverseTools(
        SearchCharactersUseCase(repository),
        GetCharacterDetailUseCase(repository),
        GetCharactersByIdsUseCase(repository),
        SearchLocationsUseCase(locationRepository),
        SearchEpisodesUseCase(episodeRepository),
    )

    @Test
    fun searchCharactersMapsArgumentsAndCapsResults() = runTest {
        repository.searchResult =
            Result.success(CharacterPage((1..25).map(::testCharacter), totalCount = 54, nextPage = 2))

        val result = Json.parseToJsonElement(tools.searchCharacters(name = "rick", status = "DEAD")).jsonObject

        assertEquals(
            CharacterFilter(name = "rick", status = CharacterStatus.Dead),
            repository.searchRequests.single().first,
        )
        val characters = result.getValue("characters").jsonArray
        assertEquals(20, characters.size)
        assertEquals(54, result.getValue("totalCount").jsonPrimitive.int)
        assertEquals(1, characters.first().jsonObject.getValue("id").jsonPrimitive.int)
        assertTrue(result.getValue("hasMore").jsonPrimitive.boolean)
    }

    @Test
    fun invalidStatusReturnsErrorWithoutSearching() = runTest {
        val result = Json.parseToJsonElement(tools.searchCharacters(status = "zombie")).jsonObject

        assertTrue(result.getValue("error").jsonPrimitive.content.contains("zombie"))
        assertTrue(repository.searchRequests.isEmpty())
    }

    @Test
    fun getCharactersByIdsRejectsTooManyIdsWithoutFetching() = runTest {
        val result = Json.parseToJsonElement(tools.getCharactersByIds((1..21).toList())).jsonObject

        assertTrue(result.containsKey("error"))
        assertTrue(repository.requestedIdLists.isEmpty())
    }

    @Test
    fun searchLocationsReturnsResidentIdsForFollowUpLookups() = runTest {
        locationRepository.searchResult = Result.success(
            LocationPage(
                listOf(
                    LocationDetail(
                        id = 1,
                        name = "Earth (C-137)",
                        type = "Planet",
                        dimension = "Dimension C-137",
                        residents = listOf(
                            "https://rickandmortyapi.com/api/character/38",
                            "https://rickandmortyapi.com/api/character/45",
                        ),
                    ),
                ),
                totalCount = 1,
                nextPage = null,
            ),
        )

        val result = Json.parseToJsonElement(tools.searchLocations(name = "earth")).jsonObject

        assertEquals(LocationFilter(name = "earth"), locationRepository.searchRequests.single().first)
        val location = result.getValue("locations").jsonArray.single().jsonObject
        assertEquals(2, location.getValue("residentCount").jsonPrimitive.int)
        assertEquals(listOf(38, 45), location.getValue("residentIds").jsonArray.map { it.jsonPrimitive.int })
    }

    @Test
    fun searchEpisodesByCodeReturnsCharacterIds() = runTest {
        episodeRepository.searchResult = Result.success(
            EpisodePage(
                listOf(testEpisode(id = 12, episodeCode = "S02E01", characterIds = listOf(1, 2))),
                totalCount = 1,
            ),
        )

        val result = Json.parseToJsonElement(tools.searchEpisodes(code = "S02")).jsonObject

        assertEquals(null to "S02", episodeRepository.searchRequests.single())
        val episode = result.getValue("episodes").jsonArray.single().jsonObject
        assertEquals("S02E01", episode.getValue("code").jsonPrimitive.content)
        assertEquals(listOf(1, 2), episode.getValue("characterIds").jsonArray.map { it.jsonPrimitive.int })
        assertFalse(result.getValue("hasMore").jsonPrimitive.boolean)
    }

    // The API sends 20 episodes per page, so a full first page must not look like all of them.
    @Test
    fun searchEpisodesReportsTotalWhenThereAreMorePages() = runTest {
        episodeRepository.searchResult =
            Result.success(EpisodePage((1..20).map { testEpisode(id = it) }, totalCount = 51))

        val result = Json.parseToJsonElement(tools.searchEpisodes()).jsonObject

        assertEquals(20, result.getValue("episodes").jsonArray.size)
        assertEquals(51, result.getValue("totalCount").jsonPrimitive.int)
        assertTrue(result.getValue("hasMore").jsonPrimitive.boolean)
    }

    @Test
    fun charactersInSeasonFetchesAllEpisodeCharactersInOneBatchAndFiltersByStatus() = runTest {
        episodeRepository.searchResult = Result.success(
            EpisodePage(
                listOf(
                    testEpisode(id = 12, episodeCode = "S02E01", characterIds = listOf(1, 2)),
                    testEpisode(id = 13, episodeCode = "S02E02", characterIds = listOf(2, 3)),
                ),
                totalCount = 2,
            ),
        )
        repository.charactersResult = Result.success(
            listOf(testCharacter(1), testCharacter(2).copy(status = CharacterStatus.Dead), testCharacter(3)),
        )

        val result = Json.parseToJsonElement(tools.getCharactersInSeason("s02", status = "dead")).jsonObject

        assertEquals(null to "S02", episodeRepository.searchRequests.single())
        assertEquals(listOf(listOf(1, 2, 3)), repository.requestedIdLists)
        assertEquals(1, result.getValue("matchingCount").jsonPrimitive.int)
        assertEquals(2, result.getValue("characters").jsonArray.single().jsonObject.getValue("id").jsonPrimitive.int)
    }
}
