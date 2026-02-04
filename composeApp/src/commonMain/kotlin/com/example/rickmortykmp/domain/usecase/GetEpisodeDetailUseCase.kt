package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.repository.EpisodeRepository

class GetEpisodeDetailUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(id: Int): Result<Episode> =
        if (id < 1) Result.failure(IllegalArgumentException("Episode ID must be >= 1"))
        else repository.getEpisode(id)
}

