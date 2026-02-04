package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.repository.CharacterRepository

class GetEpisodeCharactersUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(characterUrls: List<String>): Result<List<Character>> {
        val ids = characterUrls.mapNotNull { it.substringAfterLast("/").toIntOrNull() }
        return if (ids.isEmpty()) Result.success(emptyList())
        else repository.getCharacters(ids)
    }
}
