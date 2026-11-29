package io.github.uzair332g.rickmorty.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class GeminiClientTest {

    @Test
    fun sendsKeyInHeaderAndNotInUrl() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }

        // Only the outgoing request matters here, so the failed response is ignored.
        runCatching { geminiClient("SECRET123", HttpClient(engine)).models() }

        val request = engine.requestHistory.single()
        assertEquals("SECRET123", request.headers["x-goog-api-key"])
        assertFalse("SECRET123" in request.url.toString(), request.url.toString())
    }
}
