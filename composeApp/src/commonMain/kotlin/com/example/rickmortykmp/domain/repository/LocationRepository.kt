package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.LocationFilter
import com.example.rickmortykmp.domain.model.LocationPage

interface LocationRepository {
    suspend fun searchLocations(filter: LocationFilter, page: Int = 1): Result<LocationPage>
}
