package com.example.rickmortykmp.domain.model


data class EpisodeResponse(
    val info: PageInfo,
    val episodes: List<Episode>
)

data class PageInfo(
    val next: String?,
    val prev: String?
)


