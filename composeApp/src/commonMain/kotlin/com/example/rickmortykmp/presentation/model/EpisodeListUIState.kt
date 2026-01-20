package com.example.rickmortykmp.presentation.model

import com.example.rickmortykmp.domain.model.Episode


//UI states for episode List 
sealed class EpisodeListUIState {
    
    data object Initial : EpisodeListUIState()

    data class Loading(val isRefreshing: Boolean = false) : EpisodeListUIState()

    data class Success(
        val episodesBySeason: Map<Int, List<Episode>>,
        val hasMore: Boolean = false,
        val isLoadingMore: Boolean = false
    ) : EpisodeListUIState()
    
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : EpisodeListUIState()
}

