package io.github.uzair332g.rickmorty.domain.repository

import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.model.LocationPage

interface LocationRepository {
    suspend fun searchLocations(filter: LocationFilter, page: Int = 1): Result<LocationPage>
}
