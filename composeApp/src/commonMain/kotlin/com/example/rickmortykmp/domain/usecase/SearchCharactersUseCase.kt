package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.repository.CharacterRepository

class SearchCharactersUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(filter: CharacterFilter, page: Int = 1): Result<CharacterPage> =
        if (page < 1) Result.failure(IllegalArgumentException("Page must be >= 1"))
        else repository.searchCharacters(filter, page)
}
