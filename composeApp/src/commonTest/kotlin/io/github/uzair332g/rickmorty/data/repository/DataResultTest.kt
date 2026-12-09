package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.toDataError
import io.github.uzair332g.rickmorty.fakes.mockHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DataResultTest {

    private fun repositoryAnswering(status: HttpStatusCode) = repository(
        MockEngine {
            respond(
                content = """{"error":"Episode not found"}""",
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        },
    )

    private fun repository(engine: MockEngine) = DefaultEpisodeRepository(RickAndMortyApi(mockHttpClient(engine)))

    @Test
    fun missingEpisodeIsNotFound() = runTest {
        val result = repositoryAnswering(HttpStatusCode.NotFound).getEpisode(999)

        assertEquals(DataError.NotFound, result.exceptionOrNull()?.toDataError())
    }

    @Test
    fun serverErrorIsServer() = runTest {
        val result = repositoryAnswering(HttpStatusCode.ServiceUnavailable).getEpisode(1)

        assertEquals(DataError.Server, result.exceptionOrNull()?.toDataError())
    }

    @Test
    fun networkFailureIsNoConnection() = runTest {
        val result = repository(MockEngine { throw IOException("Network is unreachable") }).getEpisode(1)

        assertEquals(DataError.NoConnection, result.exceptionOrNull()?.toDataError())
    }

    @Test
    fun cancellationIsRethrownInsteadOfBecomingAnError() = runTest {
        assertFailsWith<CancellationException> {
            dataResult { throw CancellationException("The screen was closed") }
        }
    }
}
