package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository

class SearchCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(filter: CharacterFilter, page: Int = 1): Result<CharacterPage> = if (page < 1) {
        Result.failure(IllegalArgumentException("Page must be >= 1"))
    } else {
        repository.searchCharacters(filter, page)
    }
}
