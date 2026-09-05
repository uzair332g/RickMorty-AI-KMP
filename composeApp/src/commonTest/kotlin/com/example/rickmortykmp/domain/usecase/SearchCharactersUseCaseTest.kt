package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.CharacterFilter
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SearchCharactersUseCaseTest {

    @Test
    fun invalidPageFailsWithoutCallingRepository() = runTest {
        val repository = FakeCharacterRepository()

        val result = SearchCharactersUseCase(repository)(CharacterFilter(name = "rick"), page = 0)

        assertIs<IllegalArgumentException>(result.exceptionOrNull())
        assertTrue(repository.searchRequests.isEmpty())
    }
}
