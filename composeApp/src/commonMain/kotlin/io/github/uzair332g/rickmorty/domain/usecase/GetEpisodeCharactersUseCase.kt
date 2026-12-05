package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository

class GetEpisodeCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(characterUrls: List<String>): Result<List<Character>> {
        val ids = characterUrls.mapNotNull { it.substringAfterLast("/").toIntOrNull() }
        return if (ids.isEmpty()) {
            Result.success(emptyList())
        } else {
            repository.getCharacters(ids)
        }
    }
}
