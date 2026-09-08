package com.example.rickmortykmp.domain.model

/** Search filters for locations. Null or blank values are ignored. */
data class LocationFilter(
    val name: String? = null,
    val type: String? = null,
    val dimension: String? = null
)
