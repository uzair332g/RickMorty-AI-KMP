package com.example.rickmortykmp.data.repository

import com.example.rickmortykmp.data.remote.RickAndMortyApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultCharacterRepositoryTest {

    private val requestedPaths = mutableListOf<String>()

    private fun characterJson(id: Int) = """
        {
          "id": $id,
          "name": "Character $id",
          "status": "Alive",
          "species": "Human",
          "type": "",
          "gender": "Male",
          "origin": { "name": "Earth", "url": "" },
          "location": { "name": "Earth", "url": "" },
          "image": "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
          "episode": [],
          "url": "https://rickandmortyapi.com/api/character/$id",
          "created": "2017-11-04T18:48:46.250Z"
        }
    """.trimIndent()

    private fun repository(): DefaultCharacterRepository {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            requestedPaths += path
            val ids = path.substringAfterLast("/").split(",").map { it.toInt() }
            val body = if (ids.size == 1) characterJson(ids.single())
            else ids.joinToString(",", "[", "]") { characterJson(it) }
            respond(
                content = body,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        return DefaultCharacterRepository(RickAndMortyApi(client))
    }

    @Test
    fun emptyIdsReturnEmptyListWithoutNetworkCall() = runTest {
        val result = repository().getCharacters(emptyList())

        assertEquals(emptyList(), result.getOrThrow())
        assertTrue(requestedPaths.isEmpty())
    }

    @Test
    fun singleIdParsesObjectResponseIntoList() = runTest {
        val result = repository().getCharacters(listOf(1))

        assertTrue(result.isSuccess, "Expected success but got ${result.exceptionOrNull()}")
        assertEquals(listOf(1), result.getOrThrow().map { it.id })
        assertEquals(listOf("/api/character/1"), requestedPaths)
    }

    @Test
    fun multipleIdsParseArrayResponse() = runTest {
        val result = repository().getCharacters(listOf(1, 2, 3))

        assertTrue(result.isSuccess, "Expected success but got ${result.exceptionOrNull()}")
        assertEquals(listOf(1, 2, 3), result.getOrThrow().map { it.id })
        assertEquals(listOf("/api/character/1,2,3"), requestedPaths)
    }
}
