package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.domain.model.CharacterPage

interface CharacterRepository {

    suspend fun getCharacter(id: Int): Result<Character>
    suspend fun getCharacters(ids: List<Int>): Result<List<Character>>
    suspend fun searchCharacters(filter: CharacterFilter, page: Int = 1): Result<CharacterPage>
}

