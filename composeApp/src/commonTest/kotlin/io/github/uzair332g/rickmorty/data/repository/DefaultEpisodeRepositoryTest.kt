package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.fakes.mockHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultEpisodeRepositoryTest {

    @Test
    fun searchLeavesOutBlankFiltersAndKeepsTotalCount() = runTest {
        var requestedUrl: Url? = null
        val engine = MockEngine { request ->
            requestedUrl = request.url
            respond(
                content = """
                    {
                      "info": { "count": 51, "next": "https://rickandmortyapi.com/api/episode?page=2", "prev": null },
                      "results": [{
                        "id": 1,
                        "name": "Pilot",
                        "air_date": "December 2, 2013",
                        "episode": "S01E01",
                        "characters": ["https://rickandmortyapi.com/api/character/1"],
                        "url": "https://rickandmortyapi.com/api/episode/1"
                      }]
                    }
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val repository = DefaultEpisodeRepository(RickAndMortyApi(mockHttpClient(engine)))

        val page = repository.searchEpisodes(name = "", code = " ").getOrThrow()

        assertEquals(emptySet(), requestedUrl!!.parameters.names())
        assertEquals("S01E01", page.episodes.single().episodeCode)
        assertEquals(51, page.totalCount)
    }
}
