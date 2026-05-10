package com.example.rickmortykmp.presentation.model

import com.example.rickmortykmp.domain.model.Episode

/**
 *  Success payload for the Episode List screen. Used as [UIState.Success.data]
 */
data class EpisodeListData(
    val episodesBySeason: Map<Int, List<Episode>>,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false
)

