package com.example.rickmortykmp.data.mapper

import com.example.rickmortykmp.data.remote.dto.EpisodeDto
import com.example.rickmortykmp.data.remote.dto.EpisodeResponseDto
import com.example.rickmortykmp.data.remote.dto.PageInfoDto
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.model.PageInfo

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    name = name,
    airDate = air_date,
    episodeCode = episode,
    characters = characters,
    url = url
)

fun PageInfoDto.toDomain(): PageInfo = PageInfo(
    next = next,
    prev = prev
)

fun EpisodeResponseDto.toDomain(): EpisodeResponse = EpisodeResponse(
    info = info.toDomain(),
    episodes = results.map { it.toDomain() }
)

