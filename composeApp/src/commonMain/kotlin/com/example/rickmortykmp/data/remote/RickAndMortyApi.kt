package com.example.rickmortykmp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import com.example.rickmortykmp.data.remote.dto.CharacterDto
import com.example.rickmortykmp.data.remote.dto.EpisodeDto
import com.example.rickmortykmp.data.remote.dto.EpisodeResponseDto

class RickAndMortyApi(private val httpClient: HttpClient) {

    companion object {
        private const val BASE_URL = "https://rickandmortyapi.com/api"
        private const val EPISODE_ENDPOINT = "$BASE_URL/episode"
        private const val CHARACTER_ENDPOINT = "$BASE_URL/character"
    }

    // Episode endpoints!

    suspend fun getEpisodes(page: Int): EpisodeResponseDto =
        httpClient.get(EPISODE_ENDPOINT) { parameter("page", page) }.body()

    suspend fun getEpisode(id: Int): EpisodeDto =
        httpClient.get("$EPISODE_ENDPOINT/$id").body()

    suspend fun searchEpisodes(name: String): EpisodeResponseDto =
        httpClient.get(EPISODE_ENDPOINT) { parameter("name", name) }.body()

    // Character endpoints!

    suspend fun getCharacter(id: Int): CharacterDto =
        httpClient.get("$CHARACTER_ENDPOINT/$id").body()

    // fetch multiple characters by ID !!
    suspend fun getCharacters(ids: List<Int>): List<CharacterDto> =
        httpClient.get("$CHARACTER_ENDPOINT/${ids.joinToString(",")}").body()
}
