package io.github.uzair332g.rickmorty.data.remote

import io.github.uzair332g.rickmorty.data.remote.dto.CharacterDto
import io.github.uzair332g.rickmorty.data.remote.dto.CharacterResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeDto
import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.LocationResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.PageInfoDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode

/**
 * The Rick and Morty REST API. HTTP errors throw a Ktor ResponseException instead of being read as data;
 * the repositories turn them into a DataError.
 */
class RickAndMortyApi(private val httpClient: HttpClient) {

    // Episode endpoints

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

    suspend fun getEpisode(id: Int): EpisodeDto = get("$EPISODE_ENDPOINT/$id")

    // code matches any part of the episode code, case-insensitive: "S02" is a season, "S02E01" one episode.
    suspend fun searchEpisodes(name: String? = null, code: String? = null): EpisodeResponseDto =
        search(EPISODE_ENDPOINT, empty = EpisodeResponseDto(info = PageInfoDto(), results = emptyList())) {
            parameter("name", name)
            parameter("episode", code)
        }

    private suspend fun getEpisodesPage(page: Int): EpisodeResponseDto =
        get(EPISODE_ENDPOINT) { parameter("page", page) }

    // Character endpoints

    suspend fun getCharacter(id: Int): CharacterDto = get("$CHARACTER_ENDPOINT/$id")

    // Several IDs return an array; a single ID returns an object, so the repository asks for one with getCharacter.
    suspend fun getCharacters(ids: List<Int>): List<CharacterDto> = get("$CHARACTER_ENDPOINT/${ids.joinToString(",")}")

    // Null filters are left out of the query.
    suspend fun searchCharacters(
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null,
        page: Int = 1,
    ): CharacterResponseDto =
        search(CHARACTER_ENDPOINT, empty = CharacterResponseDto(info = PageInfoDto(), results = emptyList())) {
            parameter("name", name)
            parameter("status", status)
            parameter("species", species)
            parameter("gender", gender)
            parameter("page", page)
        }

    // Location endpoints

    // Null filters are left out of the query.
    suspend fun searchLocations(
        name: String? = null,
        type: String? = null,
        dimension: String? = null,
        page: Int = 1,
    ): LocationResponseDto =
        search(LOCATION_ENDPOINT, empty = LocationResponseDto(info = PageInfoDto(), results = emptyList())) {
            parameter("name", name)
            parameter("type", type)
            parameter("dimension", dimension)
            parameter("page", page)
        }

    private suspend inline fun <reified T> get(url: String, block: HttpRequestBuilder.() -> Unit = {}): T =
        httpClient.get(url) {
            expectSuccess = true
            block()
        }.body()

    // The API answers "no matches" with 404, which here means an empty page.
    private suspend inline fun <reified T> search(url: String, empty: T, block: HttpRequestBuilder.() -> Unit): T =
        try {
            get(url, block)
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.NotFound) empty else throw e
        }

    private companion object {
        const val BASE_URL = "https://rickandmortyapi.com/api"
        const val EPISODE_ENDPOINT = "$BASE_URL/episode"
        const val CHARACTER_ENDPOINT = "$BASE_URL/character"
        const val LOCATION_ENDPOINT = "$BASE_URL/location"
    }
}
