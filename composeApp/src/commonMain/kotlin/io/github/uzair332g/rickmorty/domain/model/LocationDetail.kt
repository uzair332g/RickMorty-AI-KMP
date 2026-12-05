package io.github.uzair332g.rickmorty.domain.model

/** A full location from the API. [Location] is only the name + url reference inside a character. */
data class LocationDetail(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<String>,
)
