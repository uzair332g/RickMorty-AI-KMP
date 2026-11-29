package io.github.uzair332g.rickmorty.fakes

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.CharacterStatus
import io.github.uzair332g.rickmorty.domain.model.Episode
import io.github.uzair332g.rickmorty.domain.model.Location

private const val API = "https://rickandmortyapi.com/api"

fun testEpisode(
    id: Int = 1,
    episodeCode: String = "S01E01",
    characterIds: List<Int> = listOf(1, 2)
) = Episode(
    id = id,
    name = "Episode $id",
    airDate = "December 2, 2013",
    episodeCode = episodeCode,
    characters = characterIds.map { "$API/character/$it" },
    url = "$API/episode/$id"
)

fun testCharacter(id: Int = 1) = Character(
    id = id,
    name = "Character $id",
    status = CharacterStatus.Alive,
    species = "Human",
    type = "",
    gender = "Male",
    origin = Location("Earth", ""),
    location = Location("Earth", ""),
    image = "$API/character/avatar/$id.jpeg",
    episode = emptyList()
)
