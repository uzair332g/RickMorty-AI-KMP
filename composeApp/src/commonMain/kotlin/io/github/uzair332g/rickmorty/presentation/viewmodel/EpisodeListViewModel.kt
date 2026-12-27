package io.github.uzair332g.rickmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.toDataError
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodesUseCase
import io.github.uzair332g.rickmorty.presentation.model.EpisodeListData
import io.github.uzair332g.rickmorty.presentation.model.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EpisodeListViewModel(private val getEpisodesUseCase: GetEpisodesUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<EpisodeListData>>(UIState.Initial)
    val uiState: StateFlow<UIState<EpisodeListData>> = _uiState.asStateFlow()

    init {
        loadEpisodes()
    }

    fun refresh() = loadEpisodes(isRefreshing = true)

    fun onRefreshErrorShown() = _uiState.update { state ->
        if (state is UIState.Success) UIState.Success(state.data.copy(refreshError = null)) else state
    }

    private fun loadEpisodes(isRefreshing: Boolean = false) {
        // Episodes that are already loaded stay visible during a refresh, and also if it fails.
        val loaded = (_uiState.value as? UIState.Success)?.data
        if (_uiState.value is UIState.Loading || loaded?.isRefreshing == true) return

        viewModelScope.launch {
            _uiState.value = loaded
                ?.let { UIState.Success(it.copy(isRefreshing = true, refreshError = null)) }
                ?: UIState.Loading(isRefreshing = isRefreshing)

            val response = getEpisodesUseCase().getOrElse { throwable ->
                val error = throwable.toDataError()
                _uiState.value = loaded
                    ?.let { UIState.Success(it.copy(isRefreshing = false, refreshError = error)) }
                    ?: UIState.Error(error)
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
