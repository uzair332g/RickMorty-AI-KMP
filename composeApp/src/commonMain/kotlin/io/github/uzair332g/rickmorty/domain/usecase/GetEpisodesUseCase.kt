package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository

class GetEpisodesUseCase(
    private val repository: EpisodeRepository
) {
    suspend operator fun invoke(): Result<EpisodeResponse> =
        repository.getEpisodes()
}
