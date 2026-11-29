package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.mapper.toDomain
import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.model.LocationPage
import io.github.uzair332g.rickmorty.domain.repository.LocationRepository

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
