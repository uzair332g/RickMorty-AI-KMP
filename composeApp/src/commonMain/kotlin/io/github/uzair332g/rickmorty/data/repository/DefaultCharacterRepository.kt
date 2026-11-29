package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.mapper.toDomain
import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository

class DefaultCharacterRepository(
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

    override suspend fun searchCharacters(filter: CharacterFilter, page: Int): Result<CharacterPage> =
        runCatching {
            api.searchCharacters(
                name = filter.name?.takeIf { it.isNotBlank() },
                status = filter.status?.name?.lowercase(),
                species = filter.species?.takeIf { it.isNotBlank() },
                gender = filter.gender?.takeIf { it.isNotBlank() },
                page = page
            ).toDomain()
        }
}

