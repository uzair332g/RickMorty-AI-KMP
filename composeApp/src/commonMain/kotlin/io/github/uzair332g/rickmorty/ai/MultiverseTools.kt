package io.github.uzair332g.rickmorty.ai

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.LocationDetail
import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetCharactersByIdsUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchLocationsUseCase
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val MAX_RESULTS = 20
private val SEASON_CODE = Regex("S\\d{2}")

// Data lookups the AI agent can call
class MultiverseTools(
    private val searchCharactersUseCase: SearchCharactersUseCase,
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase,
    private val getCharactersByIdsUseCase: GetCharactersByIdsUseCase,
    private val searchLocationsUseCase: SearchLocationsUseCase,
    private val searchEpisodesUseCase: SearchEpisodesUseCase,
) {

    suspend fun searchCharacters(
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null,
    ): String {
        val parsedStatus = status?.takeIf { it.isNotBlank() }?.let { value ->
            parseStatus(value) ?: return errorJson(unknownStatus(value))
        }
        val filter = CharacterFilter(name = name, status = parsedStatus, species = species, gender = gender)
        return searchCharactersUseCase(filter).fold(
            onSuccess = { page ->
                json.encodeToString(
                    CharacterSearchResult(
                        totalCount = page.totalCount,
                        characters = page.characters.take(MAX_RESULTS).map { it.toSummary() },
                        hasMore = page.characters.size > MAX_RESULTS || page.nextPage != null,
                    ),
                )
            },
            onFailure = { errorJson(it.message ?: "Character search failed") },
        )
    }

    suspend fun getCharacter(id: Int): String = getCharacterDetailUseCase(id).fold(
        onSuccess = { json.encodeToString(it.toSummary()) },
        onFailure = { errorJson(it.message ?: "Character $id not found") },
    )

    suspend fun getCharactersByIds(ids: List<Int>): String {
        if (ids.size > MAX_RESULTS) return errorJson("Ask for at most $MAX_RESULTS characters at a time.")
        return getCharactersByIdsUseCase(ids).fold(
            onSuccess = { characters -> json.encodeToString(characters.map { it.toSummary() }) },
            onFailure = { errorJson(it.message ?: "Character lookup failed") },
        )
    }

    suspend fun searchLocations(name: String? = null, type: String? = null, dimension: String? = null): String =
        searchLocationsUseCase(LocationFilter(name = name, type = type, dimension = dimension)).fold(
            onSuccess = { page ->
                json.encodeToString(
                    LocationSearchResult(
                        totalCount = page.totalCount,
                        locations = page.locations.take(MAX_RESULTS).map { it.toSummary() },
                        hasMore = page.locations.size > MAX_RESULTS || page.nextPage != null,
                    ),
                )
            },
            onFailure = { errorJson(it.message ?: "Location search failed") },
        )

    // code like "S02" (whole season) or "S02E01" (one episode).
    suspend fun searchEpisodes(name: String? = null, code: String? = null): String =
        searchEpisodesUseCase(name, code).fold(
            onSuccess = { page ->
                val episodes = page.episodes.take(MAX_RESULTS)
                json.encodeToString(
                    EpisodeSearchResult(
                        totalCount = page.totalCount,
                        episodes = episodes.map { it.toSummary() },
                        hasMore = page.totalCount > episodes.size,
                    ),
                )
            },
            onFailure = { errorJson(it.message ?: "Episode search failed") },
        )

    // Season-wide questions in one call; otherwise the agent needs one lookup per episode and runs out of steps.
    // Each early return is a different error message for the AI, so they're clearer than one nested expression.
    @Suppress("ReturnCount")
    suspend fun getCharactersInSeason(season: String, status: String? = null): String {
        val code = season.trim().uppercase()
        if (!SEASON_CODE.matches(code)) return errorJson("Season must look like S02.")
        val statusFilter = status?.takeIf { it.isNotBlank() }?.let { value ->
            parseStatus(value) ?: return errorJson(unknownStatus(value))
        }
        val episodes = searchEpisodesUseCase(code = code).getOrElse {
            return errorJson(it.message ?: "Episode search failed")
        }.episodes
        if (episodes.isEmpty()) return errorJson("No episodes found for $code.")

        val ids = episodes.flatMap { it.characters.idsFromUrls() }.distinct()
        val characters = getCharactersByIdsUseCase(ids).getOrElse {
            return errorJson(it.message ?: "Character lookup failed")
        }
        val matching = characters.filter { statusFilter == null || it.status == statusFilter }
        return json.encodeToString(
            SeasonCharactersResult(
                season = code,
                episodeCount = episodes.size,
                matchingCount = matching.size,
                characters = matching.take(MAX_RESULTS).map { it.toSummary() },
                hasMore = matching.size > MAX_RESULTS,
            ),
        )
    }

    private fun parseStatus(value: String): CharacterStatus? =
        CharacterStatus.entries.find { it.name.equals(value.trim(), ignoreCase = true) }

    private fun unknownStatus(value: String) = "Unknown status '$value'. Use alive, dead or unknown."

    private fun errorJson(message: String): String = json.encodeToString(ToolError(message))

    private companion object {
        val json = Json { encodeDefaults = true }
    }
}

@Serializable
private data class SeasonCharactersResult(
    val season: String,
    val episodeCount: Int,
    val matchingCount: Int,
    val characters: List<CharacterSummary>,
    val hasMore: Boolean,
)

@Serializable
private data class CharacterSearchResult(
    val totalCount: Int,
    val characters: List<CharacterSummary>,
    val hasMore: Boolean,
)

@Serializable
private data class CharacterSummary(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: String,
    val location: String,
    val episodeCount: Int,
)

@Serializable
private data class ToolError(val error: String)

@Serializable
private data class LocationSearchResult(val totalCount: Int, val locations: List<LocationSummary>, val hasMore: Boolean)

@Serializable
private data class LocationSummary(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentCount: Int,
    val residentIds: List<Int>,
)

@Serializable
private data class EpisodeSearchResult(val totalCount: Int, val episodes: List<EpisodeSummary>, val hasMore: Boolean)

@Serializable
private data class EpisodeSummary(
    val id: Int,
    val name: String,
    val code: String,
    val airDate: String,
    val characterCount: Int,
    val characterIds: List<Int>,
)

private fun Episode.toSummary() = EpisodeSummary(
    id = id,
    name = name,
    code = episodeCode,
    airDate = airDate,
    characterCount = characters.size,
    characterIds = characters.idsFromUrls().take(MAX_RESULTS),
)

private fun List<String>.idsFromUrls(): List<Int> = mapNotNull { it.substringAfterLast("/").toIntOrNull() }

private fun LocationDetail.toSummary() = LocationSummary(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentCount = residents.size,
    residentIds = residents.idsFromUrls().take(MAX_RESULTS),
)

private fun Character.toSummary() = CharacterSummary(
    id = id,
    name = name,
    status = status.name.lowercase(),
    species = species,
    type = type,
    gender = gender,
    origin = origin.displayName,
    location = location.displayName,
    episodeCount = episode.size,
)
