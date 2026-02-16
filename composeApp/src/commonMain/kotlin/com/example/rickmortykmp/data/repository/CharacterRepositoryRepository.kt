package com.example.rickmortykmp.data.repository

import com.example.rickmortykmp.data.mapper.toDomain
import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.repository.CharacterRepository

class CharacterRepositoryRepository(
    private val api: RickAndMortyApi
) : CharacterRepository {

    override suspend fun getCharacter(id: Int): Result<Character> = runCatching {
        api.getCharacter(id).toDomain()
    }

    override suspend fun getCharacters(ids: List<Int>): Result<List<Character>> = runCatching {
        when {
            ids.isEmpty() -> emptyList()
            ids.size == 1 -> listOf(api.getCharacter(ids.first()).toDomain())
            else -> api.getCharacters(ids).map { it.toDomain() }
        }
    }
}

