package io.github.uzair332g.rickmorty.fakes

import io.github.uzair332g.rickmorty.domain.model.LocationFilter
import io.github.uzair332g.rickmorty.domain.model.LocationPage
import io.github.uzair332g.rickmorty.domain.repository.LocationRepository

class FakeLocationRepository : LocationRepository {

    var searchResult: Result<LocationPage> = Result.success(LocationPage(emptyList(), totalCount = 0, nextPage = null))
    val searchRequests = mutableListOf<Pair<LocationFilter, Int>>()

    override suspend fun searchLocations(filter: LocationFilter, page: Int): Result<LocationPage> {
        searchRequests += filter to page
        return searchResult
    }
}
