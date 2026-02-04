package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.Character

interface CharacterRepository {

    suspend fun getCharacter(id: Int): Result<Character>
    suspend fun getCharacters(ids: List<Int>): Result<List<Character>>
}

