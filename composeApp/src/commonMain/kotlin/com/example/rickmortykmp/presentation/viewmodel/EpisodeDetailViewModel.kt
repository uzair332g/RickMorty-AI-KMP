package com.example.rickmortykmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterStatus
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.Location
import com.example.rickmortykmp.presentation.model.EpisodeDetailUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


// will use GetEpisodeDetailUseCase(episodeId) and GetEpisodeCharactersUseCase(episode.characters)
class EpisodeDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<EpisodeDetailUIState>(EpisodeDetailUIState.Initial)
    val uiState: StateFlow<EpisodeDetailUIState> = _uiState.asStateFlow()

    fun loadEpisode(episodeId: Int) {
        viewModelScope.launch {
            _uiState.value = EpisodeDetailUIState.Loading

            // will replace with GetEpisodeDetailUseCase(episodeId)!
            val episode = mockEpisodes.find { it.id == episodeId } ?: mockEpisodes.first()

            _uiState.value = EpisodeDetailUIState.Success(
                episode = episode,
                isLoadingCharacters = true
            )

            // will replace with GetEpisodeCharactersUseCase(episode.characters)!
            val successState = _uiState.value as? EpisodeDetailUIState.Success ?: return@launch
            _uiState.value = successState.copy(
                characters = mockCharacters,
                isLoadingCharacters = false
            )
        }
    }

    fun retry(episodeId: Int) = loadEpisode(episodeId)
}

// Remove mocks in future with usecases GetEpisodeDetailUseCase GetEpisodeCharactersUseCase

private val mockEpisodes = listOf(
    Episode(
        id = 1,
        name = "Pilot",
        airDate = "December 2, 2013",
        episodeCode = "S01E01",
        characters = (1..5).map { "https://rickandmortyapi.com/api/character/$it" },
        url = "https://rickandmortyapi.com/api/episode/1"
    ),
    Episode(
        id = 2,
        name = "Lawnmower Dog",
        airDate = "December 9, 2013",
        episodeCode = "S01E02",
        characters = (1..4).map { "https://rickandmortyapi.com/api/character/$it" },
        url = "https://rickandmortyapi.com/api/episode/2"
    )
)

private val mockCharacters = listOf(
    Character(
        id = 1,
        name = "Rick Sanchez",
        status = CharacterStatus.Alive,
        species = "Human",
        type = "",
        gender = "Male",
        origin = Location("Earth (C-137)", "https://rickandmortyapi.com/api/location/1"),
        location = Location("Citadel of Ricks", "https://rickandmortyapi.com/api/location/3"),
        image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episode = listOf("https://rickandmortyapi.com/api/episode/1")
    ),
    Character(
        id = 2,
        name = "Morty Smith",
        status = CharacterStatus.Alive,
        species = "Human",
        type = "",
        gender = "Male",
        origin = Location("Earth (C-137)", "https://rickandmortyapi.com/api/location/1"),
        location = Location(
            "Earth (Replacement Dimension)",
            "https://rickandmortyapi.com/api/location/20"
        ),
        image = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
        episode = listOf("https://rickandmortyapi.com/api/episode/1")
    )
)

