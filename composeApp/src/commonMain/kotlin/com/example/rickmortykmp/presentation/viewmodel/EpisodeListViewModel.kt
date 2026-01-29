package com.example.rickmortykmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.usecase.GetEpisodesUseCase
import com.example.rickmortykmp.presentation.model.EpisodeListUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EpisodeListViewModel(
    private val getEpisodesUseCase: GetEpisodesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<EpisodeListUIState>(EpisodeListUIState.Initial)
    val uiState: StateFlow<EpisodeListUIState> = _uiState.asStateFlow()

    init { loadEpisodes() }

    fun refresh() = loadEpisodes(isRefreshing = true)

    private fun loadEpisodes(isRefreshing: Boolean = false) {
        if (_uiState.value is EpisodeListUIState.Loading) return

        viewModelScope.launch {
            _uiState.value = EpisodeListUIState.Loading(isRefreshing = isRefreshing)

            val allEpisodes = mutableListOf<Episode>()
            var page = 1
            var hasMore = true

            while (hasMore) {
                val response = getEpisodesUseCase(page).getOrElse { throwable ->
                    _uiState.value = EpisodeListUIState.Error(
                        message = throwable.message ?: "Failed to load episodes",
                        throwable = throwable
                    )
                    return@launch
                }
                allEpisodes.addAll(response.episodes)
                hasMore = response.info.next != null
                page++
            }

            _uiState.value = EpisodeListUIState.Success(
                episodesBySeason = allEpisodes.groupBySeason()
            )
        }
    }
}

internal fun List<Episode>.groupBySeason(): Map<Int, List<Episode>> =
    groupBy { it.episodeCode.substringAfter("S").substringBefore("E").toIntOrNull() ?: 0 }
        .entries.sortedBy { it.key }
        .associate { it.key to it.value }

