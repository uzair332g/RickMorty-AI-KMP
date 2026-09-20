package com.example.rickmortykmp.ai

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Data lookups the AI agent can call. Results are short JSON so they fit in the model's context.
class MultiverseTools(
    private val searchCharactersUseCase: SearchCharactersUseCase,
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase
) {

    suspend fun searchCharacters(
        name: String? = null,
        status: String? = null,
        species: String? = null,
        gender: String? = null
    ): String {
        val parsedStatus = status?.takeIf { it.isNotBlank() }?.let { value ->
            CharacterStatus.entries.find { it.name.equals(value.trim(), ignoreCase = true) }
                ?: return errorJson("Unknown status '$value'. Use alive, dead or unknown.")
        }
        val filter = CharacterFilter(name = name, status = parsedStatus, species = species, gender = gender)
        return searchCharactersUseCase(filter).fold(
            onSuccess = { page ->
                json.encodeToString(
                    CharacterSearchResult(
                        characters = page.characters.take(MAX_RESULTS).map { it.toSummary() },
                        hasMore = page.characters.size > MAX_RESULTS || page.nextPage != null
                    )
                )
            },
            onFailure = { errorJson(it.message ?: "Character search failed") }
        )
    }

    suspend fun getCharacter(id: Int): String =
        getCharacterDetailUseCase(id).fold(
            onSuccess = { json.encodeToString(it.toSummary()) },
            onFailure = { errorJson(it.message ?: "Character $id not found") }
        )

    private fun errorJson(message: String): String = json.encodeToString(ToolError(message))

    private companion object {
        const val MAX_RESULTS = 20
        val json = Json { encodeDefaults = true }
    }
}

@Serializable
private data class CharacterSearchResult(
    val characters: List<CharacterSummary>,
    val hasMore: Boolean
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
    val episodeCount: Int
)

@Serializable
private data class ToolError(val error: String)

private fun Character.toSummary() = CharacterSummary(
    id = id,
    name = name,
    status = status.name.lowercase(),
    species = species,
    type = type,
    gender = gender,
    origin = origin.displayName,
    location = location.displayName,
    episodeCount = episode.size
)
