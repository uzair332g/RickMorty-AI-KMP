package io.github.uzair332g.rickmorty.data.remote.dto

import kotlinx.serialization.Serializable

// Full location. LocationDto is only the name + url reference inside a character.
@Serializable
data class LocationDetailDto(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<String>,
    val url: String,
)
