package io.github.uzair332g.rickmorty.ai

import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetCharactersByIdsUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchLocationsUseCase
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.FakeLocationRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MultiverseKoogToolsTest {

    private val characterRepository = FakeCharacterRepository()
    private val registry = multiverseToolRegistry(
        MultiverseTools(
            SearchCharactersUseCase(characterRepository),
            GetCharacterDetailUseCase(characterRepository),
            GetCharactersByIdsUseCase(characterRepository),
            SearchLocationsUseCase(FakeLocationRepository()),
            SearchEpisodesUseCase(FakeEpisodeRepository()),
        ),
    )

    @Test
    fun registryExposesToolsWithOptionalFiltersAndRequiredIds() {
        val descriptors = registry.tools.associate { it.name to it.descriptor }

        assertEquals(
            setOf(
                "search_characters",
                "get_character",
                "get_characters_by_ids",
                "search_locations",
                "search_episodes",
                "get_characters_in_season",
            ),
            descriptors.keys,
        )
        val search = descriptors.getValue("search_characters")
        assertTrue(search.requiredParameters.isEmpty())
        assertEquals(setOf("name", "status", "species", "gender"), search.optionalParameters.map { it.name }.toSet())
        assertEquals(listOf("ids"), descriptors.getValue("get_characters_by_ids").requiredParameters.map { it.name })
    }
}
