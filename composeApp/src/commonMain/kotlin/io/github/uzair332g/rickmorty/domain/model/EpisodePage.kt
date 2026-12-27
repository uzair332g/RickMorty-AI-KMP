package io.github.uzair332g.rickmorty.domain.model

/** The first page of an episode search. [totalCount] is the number of matches on all pages. */
data class EpisodePage(val episodes: List<Episode>, val totalCount: Int)
