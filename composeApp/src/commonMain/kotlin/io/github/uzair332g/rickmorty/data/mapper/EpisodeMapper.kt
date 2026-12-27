package io.github.uzair332g.rickmorty.data.mapper

import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeDto
import io.github.uzair332g.rickmorty.data.remote.dto.EpisodeResponseDto
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.EpisodePage

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    episodeCode = episode,
    characters = characters,
    url = url,
)

fun EpisodeResponseDto.toDomain(): EpisodePage = EpisodePage(
    episodes = results.map { it.toDomain() },
    totalCount = info.count,
)
