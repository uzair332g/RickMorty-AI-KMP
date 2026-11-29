package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.CharacterFilter
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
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
