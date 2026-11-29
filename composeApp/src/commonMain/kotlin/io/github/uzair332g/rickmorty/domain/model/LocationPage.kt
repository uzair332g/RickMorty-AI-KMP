package io.github.uzair332g.rickmorty.domain.model

data class LocationPage(
    val locations: List<LocationDetail>,
    val nextPage: Int?
)
