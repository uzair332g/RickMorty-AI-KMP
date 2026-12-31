package io.github.uzair332g.rickmorty.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

// Plain client whose engine (connection and thread pools) the REST and AI clients share via config().
internal val BaseHttpClient = named("baseHttpClient")

val networkModule = module {
    single(BaseHttpClient) { HttpClient() }
    single {
        get<HttpClient>(BaseHttpClient).config {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 15_000
            }
            // Debug only: logs would otherwise go to logcat / the console in release builds.
            if (isDebugBuild) {
                install(Logging) {
                    level = LogLevel.INFO
                }
            }
            defaultRequest {
                header(HttpHeaders.Accept, ContentType.Application.Json)
            }
        }
    }
}
