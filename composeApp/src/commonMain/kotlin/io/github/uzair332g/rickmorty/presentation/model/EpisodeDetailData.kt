package io.github.uzair332g.rickmorty.presentation.model

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.Episode

/**
 *  Success payload for the Episode Detail screen. Used as [UIState.Success.data]
 */
data class EpisodeDetailData(
    val episode: Episode,
    val characters: List<Character>? = null,
    val isLoadingCharacters: Boolean = false,
    val charactersError: DataError? = null,
)
