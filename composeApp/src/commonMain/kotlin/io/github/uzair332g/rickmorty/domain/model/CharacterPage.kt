package io.github.uzair332g.rickmorty.domain.model

data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?
)
