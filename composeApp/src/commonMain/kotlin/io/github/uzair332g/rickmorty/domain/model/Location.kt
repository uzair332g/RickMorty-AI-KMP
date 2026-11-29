package io.github.uzair332g.rickmorty.domain.model

data class Location(
    val name: String,
    val url: String
) {
    val displayName: String get() = name.ifEmpty { "Unknown" }
}

