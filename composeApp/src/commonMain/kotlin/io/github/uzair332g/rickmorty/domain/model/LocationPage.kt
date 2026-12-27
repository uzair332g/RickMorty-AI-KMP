package io.github.uzair332g.rickmorty.domain.model

/** One page of a location search. [totalCount] is the number of matches on all pages. */
data class LocationPage(val locations: List<LocationDetail>, val totalCount: Int, val nextPage: Int?)
