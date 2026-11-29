package io.github.uzair332g.rickmorty.fakes

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun characterJson(id: Int) = """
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

fun mockHttpClient(engine: MockEngine) = HttpClient(engine) {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
}
