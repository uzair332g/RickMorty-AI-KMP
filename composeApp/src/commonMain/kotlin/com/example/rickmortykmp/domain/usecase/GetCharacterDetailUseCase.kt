package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.repository.CharacterRepository

class GetCharacterDetailUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(id: Int): Result<Character> =
        if (id < 1) Result.failure(IllegalArgumentException("Character ID must be >= 1"))
        else repository.getCharacter(id)
}
