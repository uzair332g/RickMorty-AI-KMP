package com.example.rickmortykmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LocationResponseDto(
    val info: PageInfoDto,
    val results: List<LocationDetailDto>
)
