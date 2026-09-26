package com.example.rickmortykmp.ai

import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.model.LocationDetail
import com.example.rickmortykmp.domain.model.LocationFilter
import com.example.rickmortykmp.domain.model.LocationPage
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.GetCharactersByIdsUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import com.example.rickmortykmp.domain.usecase.SearchLocationsUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeLocationRepository
import com.example.rickmortykmp.fakes.testCharacter
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MultiverseToolsTest {

    private val repository = FakeCharacterRepository()
    private val locationRepository = FakeLocationRepository()
    private val tools = MultiverseTools(
        SearchCharactersUseCase(repository),
        GetCharacterDetailUseCase(repository),
        GetCharactersByIdsUseCase(repository),
        SearchLocationsUseCase(locationRepository)
    )

    @Test
    fun searchCharactersMapsArgumentsAndCapsResults() = runTest {
        repository.searchResult = Result.success(CharacterPage((1..25).map(::testCharacter), nextPage = null))

        val result = Json.parseToJsonElement(tools.searchCharacters(name = "rick", status = "DEAD")).jsonObject

        assertEquals(CharacterFilter(name = "rick", status = CharacterStatus.Dead), repository.searchRequests.single().first)
        val characters = result.getValue("characters").jsonArray
        assertEquals(20, characters.size)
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
                            "https://rickandmortyapi.com/api/character/45"
                        )
                    )
                ),
                nextPage = null
            )
        )

        val result = Json.parseToJsonElement(tools.searchLocations(name = "earth")).jsonObject

        assertEquals(LocationFilter(name = "earth"), locationRepository.searchRequests.single().first)
        val location = result.getValue("locations").jsonArray.single().jsonObject
        assertEquals(2, location.getValue("residentCount").jsonPrimitive.int)
        assertEquals(listOf(38, 45), location.getValue("residentIds").jsonArray.map { it.jsonPrimitive.int })
    }
}
