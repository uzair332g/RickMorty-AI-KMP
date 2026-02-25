package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.repository.EpisodeRepository

class GetEpisodesUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(): Result<EpisodeResponse> =
        repository.getEpisodes()
}
