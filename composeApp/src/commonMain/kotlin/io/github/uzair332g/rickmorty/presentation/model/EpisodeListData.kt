package io.github.uzair332g.rickmorty.presentation.model

import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.Episode

/**
 *  Success payload for the Episode List screen. Used as [UIState.Success.data]
 */
data class EpisodeListData(
    val episodesBySeason: Map<Int, List<Episode>>,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    // Set when a refresh failed. The episodes already loaded stay on screen.
    val refreshError: DataError? = null,
)
