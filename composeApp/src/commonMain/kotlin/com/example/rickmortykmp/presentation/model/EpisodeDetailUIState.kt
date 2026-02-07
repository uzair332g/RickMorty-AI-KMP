package com.example.rickmortykmp.presentation.model

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.Episode

sealed class EpisodeDetailUIState {

    data object Initial : EpisodeDetailUIState()

    data object Loading : EpisodeDetailUIState()

    data class Success(
        val episode: Episode,
        val characters: List<Character>? = null,
        val isLoadingCharacters: Boolean = false,
        val charactersError: String? = null
    ) : EpisodeDetailUIState()

    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : EpisodeDetailUIState()
}

