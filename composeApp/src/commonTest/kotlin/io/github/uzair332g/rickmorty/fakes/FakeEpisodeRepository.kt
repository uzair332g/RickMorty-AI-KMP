package io.github.uzair332g.rickmorty.fakes

import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.EpisodePage
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository
import kotlinx.coroutines.CompletableDeferred

class FakeEpisodeRepository : EpisodeRepository {

    var episodesResult: Result<EpisodeResponse> = Result.success(EpisodeResponse(emptyList()))
    var episodeResult: Result<Episode> = Result.failure(IllegalStateException("episodeResult not set"))
    var searchResult: Result<EpisodePage> = Result.success(EpisodePage(emptyList(), totalCount = 0))

    var gate: CompletableDeferred<Unit>? = null

    var getEpisodesCalls = 0
        private set
    val requestedEpisodeIds = mutableListOf<Int>()
    val searchRequests = mutableListOf<Pair<String?, String?>>()

    override suspend fun getEpisodes(): Result<EpisodeResponse> {
        getEpisodesCalls++
        gate?.await()
        return episodesResult
    }

    override suspend fun getEpisode(id: Int): Result<Episode> {
        requestedEpisodeIds += id
        gate?.await()
        return episodeResult
    }

    override suspend fun searchEpisodes(name: String?, code: String?): Result<EpisodePage> {
        searchRequests += name to code
        gate?.await()
        return searchResult
    }
}
