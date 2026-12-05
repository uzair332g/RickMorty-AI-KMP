package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository

class GetEpisodeDetailUseCase(private val repository: EpisodeRepository) {
    suspend operator fun invoke(id: Int): Result<Episode> = if (id < 1) {
        Result.failure(IllegalArgumentException("Episode ID must be >= 1"))
    } else {
        repository.getEpisode(id)
    }
}
