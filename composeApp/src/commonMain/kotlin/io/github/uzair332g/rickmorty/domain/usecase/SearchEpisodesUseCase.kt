package io.github.uzair332g.rickmorty.domain.usecase

import io.github.uzair332g.rickmorty.domain.model.EpisodePage
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository

class SearchEpisodesUseCase(private val repository: EpisodeRepository) {
    suspend operator fun invoke(name: String? = null, code: String? = null): Result<EpisodePage> =
        repository.searchEpisodes(name, code)
}
