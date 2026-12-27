package io.github.uzair332g.rickmorty.domain.repository

import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.EpisodePage
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse

interface EpisodeRepository {
    suspend fun getEpisodes(): Result<EpisodeResponse>
    suspend fun getEpisode(id: Int): Result<Episode>
    suspend fun searchEpisodes(name: String? = null, code: String? = null): Result<EpisodePage>
}
