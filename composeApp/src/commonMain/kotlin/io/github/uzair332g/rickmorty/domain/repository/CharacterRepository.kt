package io.github.uzair332g.rickmorty.domain.repository

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterPage

interface CharacterRepository {

    suspend fun getCharacter(id: Int): Result<Character>
    suspend fun getCharacters(ids: List<Int>): Result<List<Character>>
    suspend fun searchCharacters(filter: CharacterFilter, page: Int = 1): Result<CharacterPage>
}

