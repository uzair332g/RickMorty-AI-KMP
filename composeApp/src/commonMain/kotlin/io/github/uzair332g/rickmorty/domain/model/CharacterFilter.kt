package io.github.uzair332g.rickmorty.domain.model

// Search filters for characters. Null or blank values are ignored.
data class CharacterFilter(
    val name: String? = null,
    val status: CharacterStatus? = null,
    val species: String? = null,
    val gender: String? = null,
)
