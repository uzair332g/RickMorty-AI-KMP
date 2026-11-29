package io.github.uzair332g.rickmorty.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LocationResponseDto(
    val info: PageInfoDto,
    val results: List<LocationDetailDto>
)
