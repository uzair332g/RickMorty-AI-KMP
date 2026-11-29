package io.github.uzair332g.rickmorty.data.remote.dto

import kotlinx.serialization.Serializable

//JSON representation of episode from api
@Serializable
data class EpisodeDto(
    val id: Int,
    val name: String,
    val air_date: String,
    val episode: String,
    val characters: List<String>,
    val url: String
)

