package com.example.rickmortykmp.fakes

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterPage
import com.example.rickmortykmp.domain.repository.CharacterRepository
import kotlinx.coroutines.CompletableDeferred

class FakeCharacterRepository : CharacterRepository {

    var charactersResult: Result<List<Character>> = Result.success(emptyList())
    var characterResult: Result<Character> = Result.failure(IllegalStateException("characterResult not set"))
    var searchResult: Result<CharacterPage> = Result.success(CharacterPage(emptyList(), nextPage = null))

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
