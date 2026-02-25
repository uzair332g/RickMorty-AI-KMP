package com.example.rickmortykmp.data.mapper

import com.example.rickmortykmp.data.remote.dto.EpisodeDto
import com.example.rickmortykmp.data.remote.dto.EpisodeResponseDto
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.EpisodeResponse

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    name = name,
    airDate = air_date,
    episodeCode = episode,
    characters = characters,
    url = url
)

fun EpisodeResponseDto.toDomain(): EpisodeResponse = EpisodeResponse(
    episodes = results.map { it.toDomain() }
)
