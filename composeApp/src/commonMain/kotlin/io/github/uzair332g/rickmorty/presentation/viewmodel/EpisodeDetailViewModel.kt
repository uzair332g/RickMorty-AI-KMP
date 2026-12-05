package io.github.uzair332g.rickmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodeCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodeDetailUseCase
import io.github.uzair332g.rickmorty.presentation.model.EpisodeDetailData
import io.github.uzair332g.rickmorty.presentation.model.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EpisodeDetailViewModel(
    private val getEpisodeDetailUseCase: GetEpisodeDetailUseCase,
    private val getEpisodeCharactersUseCase: GetEpisodeCharactersUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<EpisodeDetailData>>(UIState.Initial)
    val uiState: StateFlow<UIState<EpisodeDetailData>> = _uiState.asStateFlow()

    fun loadEpisode(episodeId: Int) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading()

            getEpisodeDetailUseCase(episodeId).fold(
                onSuccess = { episode ->
                    _uiState.value = UIState.Success(
                        EpisodeDetailData(episode = episode, isLoadingCharacters = true),
                    )

                    getEpisodeCharactersUseCase(episode.characters).fold(
                        onSuccess = { characters ->
                            val current = (_uiState.value as? UIState.Success<EpisodeDetailData>)
                                ?: return@fold
                            _uiState.value = UIState.Success(
                                current.data.copy(
                                    characters = characters,
                                    isLoadingCharacters = false,
                                ),
                            )
                        },
                        onFailure = { throwable ->
                            val current = (_uiState.value as? UIState.Success<EpisodeDetailData>)
                                ?: return@fold
                            _uiState.value = UIState.Success(
                                current.data.copy(
                                    isLoadingCharacters = false,
                                    charactersError = throwable.message ?: "Failed to load characters",
                                ),
                            )
                        },
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = UIState.Error(
                        message = throwable.message ?: "Failed to load episode",
                        throwable = throwable,
                    )
                },
            )
        }
    }

    fun retry(episodeId: Int) = loadEpisode(episodeId)
}
