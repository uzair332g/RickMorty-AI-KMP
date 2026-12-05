package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.model.LocationPage
import io.github.uzair332g.rickmorty.domain.repository.LocationRepository

class SearchLocationsUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(filter: LocationFilter, page: Int = 1): Result<LocationPage> = if (page < 1) {
        Result.failure(IllegalArgumentException("Page must be >= 1"))
    } else {
        repository.searchLocations(filter, page)
    }
}
