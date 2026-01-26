package com.example.rickmortykmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class EpisodeResponseDto(
    val info: PageInfoDto,
    val results: List<EpisodeDto>
)

