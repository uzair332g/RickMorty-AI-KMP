package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.repository.EpisodeRepository

class GetEpisodesUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(page: Int = 1): Result<EpisodeResponse> =
        if (page < 1) Result.failure(IllegalArgumentException("Page must be >= 1"))
        else repository.getEpisodes(page)
}

