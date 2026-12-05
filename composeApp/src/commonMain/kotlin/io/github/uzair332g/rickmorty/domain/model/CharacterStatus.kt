package io.github.uzair332g.rickmorty.domain.model

enum class CharacterStatus {
    Alive,
    Dead,
    Unknown,
    ;

    companion object {
        fun from(value: String) = entries.find {
            it.name.equals(value, ignoreCase = true)
        } ?: Unknown
    }
}
