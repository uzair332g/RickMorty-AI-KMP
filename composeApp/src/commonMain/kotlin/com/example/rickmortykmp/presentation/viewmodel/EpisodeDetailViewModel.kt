package com.example.rickmortykmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortykmp.domain.usecase.GetEpisodeCharactersUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodeDetailUseCase
import com.example.rickmortykmp.presentation.model.EpisodeDetailUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EpisodeDetailViewModel(
    private val getEpisodeDetailUseCase: GetEpisodeDetailUseCase,
    private val getEpisodeCharactersUseCase: GetEpisodeCharactersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<EpisodeDetailUIState>(EpisodeDetailUIState.Initial)
    val uiState: StateFlow<EpisodeDetailUIState> = _uiState.asStateFlow()

    fun loadEpisode(episodeId: Int) {
        viewModelScope.launch {
            _uiState.value = EpisodeDetailUIState.Loading

            getEpisodeDetailUseCase(episodeId).fold(
                onSuccess = { episode ->
                    _uiState.value = EpisodeDetailUIState.Success(
                        episode = episode,
                        isLoadingCharacters = true
                    )

                    getEpisodeCharactersUseCase(episode.characters).fold(
                        onSuccess = { characters ->
                            val current = _uiState.value as? EpisodeDetailUIState.Success
                                ?: return@fold
                            _uiState.value = current.copy(
                                characters = characters,
                                isLoadingCharacters = false
                            )
                        },
                        onFailure = { throwable ->
                            val current = _uiState.value as? EpisodeDetailUIState.Success
                                ?: return@fold
                            _uiState.value = current.copy(
                                isLoadingCharacters = false,
                                charactersError = throwable.message ?: "Failed to load characters"
                            )
                        }
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = EpisodeDetailUIState.Error(
                        message = throwable.message ?: "Failed to load episode",
                        throwable = throwable
                    )
                }
            )
        }
    }

    fun retry(episodeId: Int) = loadEpisode(episodeId)
}


