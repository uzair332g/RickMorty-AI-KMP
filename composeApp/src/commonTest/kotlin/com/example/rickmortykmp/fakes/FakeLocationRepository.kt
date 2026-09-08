package com.example.rickmortykmp.fakes

import com.example.rickmortykmp.domain.model.LocationFilter
import com.example.rickmortykmp.domain.model.LocationPage
import com.example.rickmortykmp.domain.repository.LocationRepository

class FakeLocationRepository : LocationRepository {

    var searchResult: Result<LocationPage> = Result.success(LocationPage(emptyList(), nextPage = null))
    val searchRequests = mutableListOf<Pair<LocationFilter, Int>>()

    override suspend fun searchLocations(filter: LocationFilter, page: Int): Result<LocationPage> {
        searchRequests += filter to page
        return searchResult
    }
}
