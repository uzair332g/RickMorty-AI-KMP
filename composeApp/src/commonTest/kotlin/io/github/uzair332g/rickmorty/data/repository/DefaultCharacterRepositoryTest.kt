package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.fakes.characterJson
import io.github.uzair332g.rickmorty.fakes.mockHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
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
            val body = if (ids.size == 1) {
                characterJson(ids.single())
            } else {
                ids.joinToString(",", "[", "]") { characterJson(it) }
            }
            respond(
                content = body,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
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

    @Test
    fun searchMapsFilterToQueryAndParsesNextPage() = runTest {
        var requestedUrl: Url? = null
        val engine = MockEngine { request ->
            requestedUrl = request.url
            respond(
                content = """
                    {
                      "info": { "next": "https://rickandmortyapi.com/api/character?page=3&status=dead", "prev": null },
                      "results": [${characterJson(8)}]
                    }
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val repository = DefaultCharacterRepository(RickAndMortyApi(mockHttpClient(engine)))

        val page = repository.searchCharacters(
            CharacterFilter(name = " ", status = CharacterStatus.Dead, species = "Human"),
            page = 2,
        ).getOrThrow()

        val params = requestedUrl!!.parameters
        assertEquals(setOf("status", "species", "page"), params.names())
        assertEquals("dead", params["status"])
        assertEquals("Human", params["species"])
        assertEquals("2", params["page"])
        assertEquals(listOf(8), page.characters.map { it.id })
        assertEquals(3, page.nextPage)
    }
}
