package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.repository.CharacterRepository

class GetCharactersByIdsUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(ids: List<Int>): Result<List<Character>> = when {
        ids.isEmpty() -> Result.success(emptyList())
        ids.any { it < 1 } -> Result.failure(IllegalArgumentException("Character IDs must be >= 1"))
        else -> repository.getCharacters(ids.distinct())
    }
}
