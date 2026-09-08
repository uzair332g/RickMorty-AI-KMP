package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.LocationFilter
import com.example.rickmortykmp.domain.model.LocationPage
import com.example.rickmortykmp.domain.repository.LocationRepository

class SearchLocationsUseCase(
    private val repository: LocationRepository
) {
    suspend operator fun invoke(filter: LocationFilter, page: Int = 1): Result<LocationPage> =
        if (page < 1) Result.failure(IllegalArgumentException("Page must be >= 1"))
        else repository.searchLocations(filter, page)
}
