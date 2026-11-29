package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.fakes.FakeLocationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SearchLocationsUseCaseTest {

    @Test
    fun invalidPageFailsWithoutCallingRepository() = runTest {
        val repository = FakeLocationRepository()

        val result = SearchLocationsUseCase(repository)(LocationFilter(name = "earth"), page = 0)

        assertIs<IllegalArgumentException>(result.exceptionOrNull())
        assertTrue(repository.searchRequests.isEmpty())
    }
}
