package io.github.uzair332g.rickmorty.fakes

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.domain.model.CharacterPage
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.CompletableDeferred

class FakeCharacterRepository : CharacterRepository {

    var charactersResult: Result<List<Character>> = Result.success(emptyList())
    var characterResult: Result<Character> = Result.failure(IllegalStateException("characterResult not set"))
    var searchResult: Result<CharacterPage> =
        Result.success(CharacterPage(emptyList(), totalCount = 0, nextPage = null))

    var gate: CompletableDeferred<Unit>? = null

    val requestedIdLists = mutableListOf<List<Int>>()
    val searchRequests = mutableListOf<Pair<CharacterFilter, Int>>()

    override suspend fun getCharacter(id: Int): Result<Character> {
        gate?.await()
        return characterResult
    }

    override suspend fun getCharacters(ids: List<Int>): Result<List<Character>> {
        requestedIdLists += ids
        gate?.await()
        return charactersResult
    }

    override suspend fun searchCharacters(filter: CharacterFilter, page: Int): Result<CharacterPage> {
        searchRequests += filter to page
        gate?.await()
        return searchResult
    }
}
