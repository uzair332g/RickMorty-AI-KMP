package io.github.uzair332g.rickmorty.data.mapper

import io.github.uzair332g.rickmorty.data.remote.dto.CharacterDto
import io.github.uzair332g.rickmorty.data.remote.dto.CharacterResponseDto
import io.github.uzair332g.rickmorty.data.remote.dto.LocationDto
import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.Location

fun LocationDto.toDomain(): Location = Location(
    name = name,
    url = url,
)

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    status = CharacterStatus.from(status),
    species = species,
    type = type,
    gender = gender,
    origin = origin.toDomain(),
    location = location.toDomain(),
    image = image,
    episode = episode,
)

fun CharacterResponseDto.toDomain(): CharacterPage = CharacterPage(
    characters = results.map { it.toDomain() },
    totalCount = info.count,
    nextPage = info.nextPageNumber(),
)
