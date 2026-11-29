package io.github.uzair332g.rickmorty.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import io.github.uzair332g.rickmorty.data.remote.dto.CharacterDto
import io.github.uzair332g.rickmorty.data.remote.dto.CharacterResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeDto
import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.LocationResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.PageInfoDto

class RickAndMortyApi(private val httpClient: HttpClient) {

    companion object {
        private const val BASE_URL = "https://rickandmortyapi.com/api"
        private const val EPISODE_ENDPOINT = "$BASE_URL/episode"
        private const val CHARACTER_ENDPOINT = "$BASE_URL/character"
        private const val LOCATION_ENDPOINT = "$BASE_URL/location"
    }

    // Episode endpoints!

    suspend fun getEpisodes(): List<EpisodeDto> {
        val allEpisodes = mutableListOf<EpisodeDto>()
        var page = 1
        var hasMore = true

        while (hasMore) {
            val response = getEpisodesPage(page)
            allEpisodes.addAll(response.results)
            hasMore = response.info.next != null
            page++
        }

        return allEpisodes
    }

    suspend fun getEpisode(id: Int): EpisodeDto =
        httpClient.get("$EPISODE_ENDPOINT/$id").body()

    // code matches any part of the episode code, case-insensitive: "S02" is a season, "S02E01" one episode.
    suspend fun searchEpisodes(name: String? = null, code: String? = null): EpisodeResponseDto {
        val response = httpClient.get(EPISODE_ENDPOINT) {
            parameter("name", name)
            parameter("episode", code)
        }
        if (response.status == HttpStatusCode.NotFound) {
            return EpisodeResponseDto(info = PageInfoDto(), results = emptyList())
        }
        return response.body()
    }

    private suspend fun getEpisodesPage(page: Int): EpisodeResponseDto =
        httpClient.get(EPISODE_ENDPOINT) { parameter("page", page) }.body()

    // Character endpoints!

    suspend fun getCharacter(id: Int): CharacterDto =
        httpClient.get("$CHARACTER_ENDPOINT/$id").body()

    // fetch multiple characters by ID !!
    suspend fun getCharacters(ids: List<Int>): List<CharacterDto> =
        httpClient.get("$CHARACTER_ENDPOINT/${ids.joinToString(",")}").body()

    // Null filters are left out of the query. The API answers "no matches" with 404, mapped to an empty page.
    suspend fun searchCharacters(
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null,
        page: Int = 1
    ): CharacterResponseDto {
        val response = httpClient.get(CHARACTER_ENDPOINT) {
            parameter("name", name)
            parameter("status", status)
            parameter("species", species)
            parameter("gender", gender)
            parameter("page", page)
        }
        if (response.status == HttpStatusCode.NotFound) {
            return CharacterResponseDto(info = PageInfoDto(), results = emptyList())
        }
        return response.body()
    }

    // Location endpoints!

    // null filters are skipped, 404 means an empty page.
    suspend fun searchLocations(
        name: String? = null,
        type: String? = null,
        dimension: String? = null,
        page: Int = 1
    ): LocationResponseDto {
        val response = httpClient.get(LOCATION_ENDPOINT) {
            parameter("name", name)
            parameter("type", type)
            parameter("dimension", dimension)
            parameter("page", page)
        }
        if (response.status == HttpStatusCode.NotFound) {
            return LocationResponseDto(info = PageInfoDto(), results = emptyList())
        }
        return response.body()
    }
}
