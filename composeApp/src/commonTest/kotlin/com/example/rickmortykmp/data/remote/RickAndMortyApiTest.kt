package com.example.rickmortykmp.data.remote

import com.example.rickmortykmp.fakes.characterJson
import com.example.rickmortykmp.fakes.mockHttpClient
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
        val api = RickAndMortyApi(mockHttpClient(MockEngine { request ->
            requestedUrls += request.url
            respond(
                content = """
                    {
                      "info": { "next": "https://rickandmortyapi.com/api/character?page=2", "prev": null },
                      "results": [${characterJson(1)}, ${characterJson(2)}]
                    }
                """.trimIndent(),
                headers = jsonHeaders
            )
        }))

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
        val api = RickAndMortyApi(mockHttpClient(MockEngine {
            respond(
                content = """{"error":"There is nothing here"}""",
                status = HttpStatusCode.NotFound,
                headers = jsonHeaders
            )
        }))

        val response = api.searchCharacters(name = "nobody")

        assertTrue(response.results.isEmpty())
        assertNull(response.info.next)
    }
}
