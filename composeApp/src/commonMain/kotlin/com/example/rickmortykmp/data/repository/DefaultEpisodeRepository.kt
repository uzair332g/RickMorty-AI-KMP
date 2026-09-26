package com.example.rickmortykmp.data.repository

import com.example.rickmortykmp.data.mapper.toDomain
import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.repository.EpisodeRepository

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
