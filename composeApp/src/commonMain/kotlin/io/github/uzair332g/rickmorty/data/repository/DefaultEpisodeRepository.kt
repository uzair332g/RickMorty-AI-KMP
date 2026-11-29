package io.github.uzair332g.rickmorty.data.repository

import io.github.uzair332g.rickmorty.data.mapper.toDomain
import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository

class DefaultEpisodeRepository(
    private val api: RickAndMortyApi
) : EpisodeRepository {

    override suspend fun getEpisodes(): Result<EpisodeResponse> = runCatching {
        EpisodeResponse(
            episodes = api.getEpisodes().map { it.toDomain() }
        )
    }

    override suspend fun getEpisode(id: Int): Result<Episode> = runCatching {
        api.getEpisode(id).toDomain()
    }

    override suspend fun searchEpisodes(name: String?, code: String?): Result<List<Episode>> = runCatching {
        api.searchEpisodes(
            name = name?.takeIf { it.isNotBlank() },
            code = code?.takeIf { it.isNotBlank() }
        ).results.map { it.toDomain() }
    }
}
