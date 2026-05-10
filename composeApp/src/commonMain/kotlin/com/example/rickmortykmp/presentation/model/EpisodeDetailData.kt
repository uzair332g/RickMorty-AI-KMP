package com.example.rickmortykmp.presentation.model

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.Episode

/**
 *  Success payload for the Episode Detail screen. Used as [UIState.Success.data]
 */
data class EpisodeDetailData(
    val episode: Episode,
    val characters: List<Character>? = null,
    val isLoadingCharacters: Boolean = false,
    val charactersError: String? = null
)

