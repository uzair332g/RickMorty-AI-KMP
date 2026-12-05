package io.github.uzair332g.rickmorty.data.remote.dto
import kotlinx.serialization.Serializable

// Character JSON from API
// status si text whcih we mapped to CharacterStatus in mapper

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: LocationDto,
    val location: LocationDto,
    val image: String,
    val episode: List<String>,
)
