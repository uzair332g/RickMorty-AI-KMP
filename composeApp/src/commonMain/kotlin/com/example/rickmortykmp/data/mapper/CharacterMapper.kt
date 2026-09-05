package com.example.rickmortykmp.data.mapper

import com.example.rickmortykmp.data.remote.dto.CharacterDto
import com.example.rickmortykmp.data.remote.dto.CharacterResponseDto
import com.example.rickmortykmp.data.remote.dto.LocationDto
import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.model.Location
import io.ktor.http.Url

fun LocationDto.toDomain(): Location = Location(
    name = name,
    url = url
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
    episode = episode
)

fun CharacterResponseDto.toDomain(): CharacterPage = CharacterPage(
    characters = results.map { it.toDomain() },
    nextPage = info.next?.let { Url(it).parameters["page"]?.toIntOrNull() }
)

