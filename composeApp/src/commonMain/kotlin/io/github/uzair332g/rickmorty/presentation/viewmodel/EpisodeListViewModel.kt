package io.github.uzair332g.rickmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodesUseCase
import io.github.uzair332g.rickmorty.presentation.model.EpisodeListData
import io.github.uzair332g.rickmorty.presentation.model.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EpisodeListViewModel(private val getEpisodesUseCase: GetEpisodesUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<EpisodeListData>>(UIState.Initial)
    val uiState: StateFlow<UIState<EpisodeListData>> = _uiState.asStateFlow()

    init {
        loadEpisodes()
    }

    fun refresh() = loadEpisodes(isRefreshing = true)

    private fun loadEpisodes(isRefreshing: Boolean = false) {
        if (_uiState.value is UIState.Loading) return

        viewModelScope.launch {
            _uiState.value = UIState.Loading(isRefreshing = isRefreshing)

            val response = getEpisodesUseCase().getOrElse { throwable ->
                _uiState.value = UIState.Error(
                    message = throwable.message ?: "Failed to load episodes",
                    throwable = throwable,
                )
                return@launch
            }

            _uiState.value = UIState.Success(
                EpisodeListData(episodesBySeason = response.episodes.groupBySeason()),
            )
        }
    }
}

internal fun List<Episode>.groupBySeason(): Map<Int, List<Episode>> =
    groupBy { it.episodeCode.substringAfter("S").substringBefore("E").toIntOrNull() ?: 0 }
        .entries.sortedBy { it.key }
        .associate { it.key to it.value }
