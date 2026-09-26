package com.example.rickmortykmp.domain.usecase

import com.example.rickmortykmp.domain.model.Episode
import com.example.rickmortykmp.domain.repository.EpisodeRepository

class SearchEpisodesUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(name: String? = null, code: String? = null): Result<List<Episode>> =
        repository.searchEpisodes(name, code)
}
