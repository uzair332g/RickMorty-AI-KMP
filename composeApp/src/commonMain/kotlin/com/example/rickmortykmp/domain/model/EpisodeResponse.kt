package com.example.rickmortykmp.domain.model

import androidx.compose.foundation.pager.PageInfo

data class EpisodeResponse(
    val info: PageInfo,
    val episodes: List<Episode>
)

data class PageInfo(
    val next: String?,
    val prev: String?
)


