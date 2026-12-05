package io.github.uzair332g.rickmorty.data.remote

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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RickAndMortyApiTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requestedUrls = mutableListOf<Url>()

    @Test
    fun searchCharactersSendsOnlyGivenFiltersAndParsesPage() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine { request ->
                    requestedUrls += request.url
                    respond(
                        content = """
                    {
                      "info": { "next": "https://rickandmortyapi.com/api/character?page=2", "prev": null },
                      "results": [${characterJson(1)}, ${characterJson(2)}]
                    }
                        """.trimIndent(),
                        headers = jsonHeaders,
                    )
                },
            ),
        )

        val response = api.searchCharacters(name = "rick", status = "dead")

        val url = requestedUrls.single()
        assertEquals("/api/character", url.encodedPath)
        assertEquals(setOf("name", "status", "page"), url.parameters.names())
        assertEquals("rick", url.parameters["name"])
        assertEquals("dead", url.parameters["status"])
        assertEquals("1", url.parameters["page"])
        assertEquals(listOf(1, 2), response.results.map { it.id })
        assertEquals("https://rickandmortyapi.com/api/character?page=2", response.info.next)
    }

    @Test
    fun searchCharactersReturnsEmptyPageWhenApiAnswers404() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine {
                    respond(
                        content = """{"error":"There is nothing here"}""",
                        status = HttpStatusCode.NotFound,
                        headers = jsonHeaders,
                    )
                },
            ),
        )

        val response = api.searchCharacters(name = "nobody")

        assertTrue(response.results.isEmpty())
        assertNull(response.info.next)
    }

    @Test
    fun searchEpisodesSendsCodeAsEpisodeFilter() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine { request ->
                    requestedUrls += request.url
                    respond(content = """{"info": {}, "results": []}""", headers = jsonHeaders)
                },
            ),
        )

        api.searchEpisodes(code = "S02")

        val url = requestedUrls.single()
        assertEquals("/api/episode", url.encodedPath)
        assertEquals(setOf("episode"), url.parameters.names())
        assertEquals("S02", url.parameters["episode"])
    }

    @Test
    fun searchEpisodesReturnsEmptyPageWhenApiAnswers404() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine {
                    respond(
                        content = """{"error":"There is nothing here"}""",
                        status = HttpStatusCode.NotFound,
                        headers = jsonHeaders,
                    )
                },
            ),
        )

        val response = api.searchEpisodes(name = "nothing")

        assertTrue(response.results.isEmpty())
    }

    @Test
    fun searchLocationsSendsOnlyGivenFiltersAndParsesPage() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine { request ->
                    requestedUrls += request.url
                    respond(
                        content = """
                    {
                      "info": { "next": null, "prev": null },
                      "results": [{
                        "id": 1,
                        "name": "Earth (C-137)",
                        "type": "Planet",
                        "dimension": "Dimension C-137",
                        "residents": ["https://rickandmortyapi.com/api/character/38"],
                        "url": "https://rickandmortyapi.com/api/location/1",
                        "created": "2017-11-10T12:42:04.162Z"
                      }]
                    }
                        """.trimIndent(),
                        headers = jsonHeaders,
                    )
                },
            ),
        )

        val response = api.searchLocations(name = "earth", dimension = "C-137")

        val url = requestedUrls.single()
        assertEquals("/api/location", url.encodedPath)
        assertEquals(setOf("name", "dimension", "page"), url.parameters.names())
        assertEquals("earth", url.parameters["name"])
        assertEquals("C-137", url.parameters["dimension"])
        val location = response.results.single()
        assertEquals("Earth (C-137)", location.name)
        assertEquals("Planet", location.type)
        assertEquals(1, location.residents.size)
    }

    @Test
    fun searchLocationsReturnsEmptyPageWhenApiAnswers404() = runTest {
        val api = RickAndMortyApi(
            mockHttpClient(
                MockEngine {
                    respond(
                        content = """{"error":"There is nothing here"}""",
                        status = HttpStatusCode.NotFound,
                        headers = jsonHeaders,
                    )
                },
            ),
        )

        val response = api.searchLocations(name = "nowhere")

        assertTrue(response.results.isEmpty())
        assertNull(response.info.next)
    }
}
