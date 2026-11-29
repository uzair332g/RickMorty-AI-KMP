package io.github.uzair332g.rickmorty.domain.model

/** Search filters for locations. Null or blank values are ignored. */
data class LocationFilter(
    val name: String? = null,
    val type: String? = null,
    val dimension: String? = null
)
