package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository

class GetCharactersByIdsUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(ids: List<Int>): Result<List<Character>> = when {
        ids.isEmpty() -> Result.success(emptyList())
        ids.any { it < 1 } -> Result.failure(IllegalArgumentException("Character IDs must be >= 1"))
        else -> repository.getCharacters(ids.distinct())
    }
}
