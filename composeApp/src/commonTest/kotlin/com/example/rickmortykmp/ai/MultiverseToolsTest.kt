package com.example.rickmortykmp.ai

import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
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
    private val tools = MultiverseTools(
        SearchCharactersUseCase(repository),
        GetCharacterDetailUseCase(repository)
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
}
