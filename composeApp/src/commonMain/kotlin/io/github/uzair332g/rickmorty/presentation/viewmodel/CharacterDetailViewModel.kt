package io.github.uzair332g.rickmorty.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.toDataError
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.presentation.model.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterDetailViewModel(private val getCharacterDetailUseCase: GetCharacterDetailUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState<Character>>(UIState.Initial)
    val uiState: StateFlow<UIState<Character>> = _uiState.asStateFlow()

    fun loadCharacter(characterId: Int) {
        viewModelScope.launch {
            _uiState.value = UIState.Loading()

            _uiState.value = getCharacterDetailUseCase(characterId).fold(
                onSuccess = { UIState.Success(it) },
                onFailure = { UIState.Error(it.toDataError()) },
            )
        }
    }

    fun retry(characterId: Int) = loadCharacter(characterId)
}
