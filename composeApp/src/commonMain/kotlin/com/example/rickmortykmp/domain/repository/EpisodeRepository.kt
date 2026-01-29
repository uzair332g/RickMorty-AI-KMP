package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.model.EpisodeResponse

interface EpisodeRepository {
    suspend fun getEpisodes(page: Int): Result<EpisodeResponse>
    suspend fun getEpisode(id: Int): Result<Episode>
    suspend fun searchEpisodes(name: String): Result<List<Episode>>
}

