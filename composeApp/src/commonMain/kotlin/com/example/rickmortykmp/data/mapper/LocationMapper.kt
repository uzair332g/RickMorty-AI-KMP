package com.example.rickmortykmp.data.mapper

import com.example.rickmortykmp.data.remote.dto.LocationDetailDto
import com.example.rickmortykmp.data.remote.dto.LocationResponseDto
import com.example.rickmortykmp.domain.model.LocationDetail
import com.example.rickmortykmp.domain.model.LocationPage

fun LocationDetailDto.toDomain(): LocationDetail = LocationDetail(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residents = residents
)

fun LocationResponseDto.toDomain(): LocationPage = LocationPage(
    locations = results.map { it.toDomain() },
    nextPage = info.nextPageNumber()
)
