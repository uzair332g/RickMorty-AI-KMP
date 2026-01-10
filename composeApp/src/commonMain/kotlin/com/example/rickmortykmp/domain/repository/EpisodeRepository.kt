package com.example.rickmortykmp.domain.repository

import com.example.rickmortykmp.domain.model.Episode

interface EpisodeRepository {
    suspend fun getEpisodes(page: Int): Result<List<Episode>>
    suspend fun getEpisode(id: Int): Result<Episode>
    suspend fun searchEpisodes(name: String): Result<List<Episode>>
}

