package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.LocationDetail
import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.fakes.mockHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultLocationRepositoryTest {

    @Test
    fun searchMapsFilterToQueryAndParsesPage() = runTest {
        var requestedUrl: Url? = null
        val engine = MockEngine { request ->
            requestedUrl = request.url
            respond(
                content = """
                    {
                      "info": { "next": "https://rickandmortyapi.com/api/location?page=2&type=planet", "prev": null },
                      "results": [{
                        "id": 1,
                        "name": "Earth (C-137)",
                        "type": "Planet",
                        "dimension": "Dimension C-137",
                        "residents": ["https://rickandmortyapi.com/api/character/38"],
                        "url": "https://rickandmortyapi.com/api/location/1"
                      }]
                    }
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val repository = DefaultLocationRepository(RickAndMortyApi(mockHttpClient(engine)))

        val page = repository.searchLocations(LocationFilter(name = "", type = "planet")).getOrThrow()

        val params = requestedUrl!!.parameters
        assertEquals(setOf("type", "page"), params.names())
        assertEquals("planet", params["type"])
        assertEquals("1", params["page"])
        assertEquals(
            LocationDetail(
                id = 1,
                name = "Earth (C-137)",
                type = "Planet",
                dimension = "Dimension C-137",
                residents = listOf("https://rickandmortyapi.com/api/character/38"),
            ),
            page.locations.single(),
        )
        assertEquals(2, page.nextPage)
    }
}
