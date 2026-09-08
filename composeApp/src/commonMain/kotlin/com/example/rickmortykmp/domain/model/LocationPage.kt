package com.example.rickmortykmp.domain.model

data class LocationPage(
    val locations: List<LocationDetail>,
    val nextPage: Int?
)
