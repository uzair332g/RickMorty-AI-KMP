package com.example.rickmortykmp.data.repository

import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.fakes.characterJson
import com.example.rickmortykmp.fakes.mockHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultCharacterRepositoryTest {

    private val requestedPaths = mutableListOf<String>()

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
        return DefaultCharacterRepository(RickAndMortyApi(mockHttpClient(engine)))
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
