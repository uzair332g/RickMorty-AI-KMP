package com.example.rickmortykmp.data.repository

import com.example.rickmortykmp.data.mapper.toDomain
import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.domain.model.LocationFilter
import com.example.rickmortykmp.domain.model.LocationPage
import com.example.rickmortykmp.domain.repository.LocationRepository

class DefaultLocationRepository(
    private val api: RickAndMortyApi
) : LocationRepository {

    override suspend fun searchLocations(filter: LocationFilter, page: Int): Result<LocationPage> =
        runCatching {
            api.searchLocations(
                name = filter.name?.takeIf { it.isNotBlank() },
                type = filter.type?.takeIf { it.isNotBlank() },
                dimension = filter.dimension?.takeIf { it.isNotBlank() },
                page = page
            ).toDomain()
        }
}
