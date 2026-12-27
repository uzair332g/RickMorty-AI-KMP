package io.github.uzair332g.rickmorty.data.mapper

import io.github.uzair332g.rickmorty.data.remote.dto.LocationDetailDto
import io.github.uzair332g.rickmorty.data.remote.dto.LocationResponseDto
import io.github.uzair332g.rickmorty.domain.model.LocationDetail
import io.github.uzair332g.rickmorty.domain.model.LocationPage

fun LocationDetailDto.toDomain(): LocationDetail = LocationDetail(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residents = residents,
)

fun LocationResponseDto.toDomain(): LocationPage = LocationPage(
    locations = results.map { it.toDomain() },
    totalCount = info.count,
    nextPage = info.nextPageNumber(),
)
