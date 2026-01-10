package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.repository.EpisodeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetEpisodesUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(page: Int = 1): Result<List<Episode>> =
        if (page < 1) Result.failure(IllegalArgumentException("Page must bee >= 1"))
        else repository.getEpisodes(page)
}

