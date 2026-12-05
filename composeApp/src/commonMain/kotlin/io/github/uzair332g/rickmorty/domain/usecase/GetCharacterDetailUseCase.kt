package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository

class GetCharacterDetailUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(id: Int): Result<Character> = if (id < 1) {
        Result.failure(IllegalArgumentException("Character ID must be >= 1"))
    } else {
        repository.getCharacter(id)
    }
}
