package com.example.rickmortykmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.presentation.model.EpisodeListUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EpisodeListViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<EpisodeListUIState>(EpisodeListUIState.Initial)

    val uiState: StateFlow<EpisodeListUIState> = _uiState.asStateFlow()

    init {
        loadEpisodes()
    }

    fun refresh() = loadEpisodes(isRefreshing = true)

    private fun loadEpisodes(isRefreshing: Boolean = false) {
        if (_uiState.value is EpisodeListUIState.Loading) return

        viewModelScope.launch {
            _uiState.value = EpisodeListUIState.Loading(isRefreshing = isRefreshing)
            _uiState.value = EpisodeListUIState.Success(
                episodesBySeason = mockEpisodes.groupBySeason(), //will replace with GetEpisodesUseCase
                hasMore = false
            )
        }
    }
}

internal fun List<Episode>.groupBySeason(): Map<Int, List<Episode>> =
    groupBy { it.episodeCode.substringAfter("S").substringBefore("E").toIntOrNull() ?: 0 }
        .entries.sortedBy { it.key }.associate { it.key to it.value }

// remova below after api integration!
private val mockEpisodes = listOf(
    Episode(
        id = 1,
        name = "Pilot",
        airDate = "December 2, 2013",
        episodeCode = "S01E01",
        characters = listOf(
            "https://rickandmortyapi.com/api/character/1",
            "https://rickandmortyapi.com/api/character/2"
        ),
        url = "https://rickandmortyapi.com/api/episode/1"
    ),
    Episode(
        id = 2,
        name = "Lawnmower Dog",
        airDate = "December 9, 2013",
        episodeCode = "S01E02",
        characters = listOf(
            "https://rickandmortyapi.com/api/character/1",
            "https://rickandmortyapi.com/api/character/2"
        ),
        url = "https://rickandmortyapi.com/api/episode/2"
    ),
    Episode(
        id = 3,
        name = "Anatomy Park",
        airDate = "December 16, 2013",
        episodeCode = "S01E03",
        characters = listOf(
            "https://rickandmortyapi.com/api/character/1",
            "https://rickandmortyapi.com/api/character/2"
        ),
        url = "https://rickandmortyapi.com/api/episode/3"
    )
)

