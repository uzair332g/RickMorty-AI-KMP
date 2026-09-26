package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.EpisodeResponse

interface EpisodeRepository {
    suspend fun getEpisodes(): Result<EpisodeResponse>
    suspend fun getEpisode(id: Int): Result<Episode>
    suspend fun searchEpisodes(name: String? = null, code: String? = null): Result<List<Episode>>
}
