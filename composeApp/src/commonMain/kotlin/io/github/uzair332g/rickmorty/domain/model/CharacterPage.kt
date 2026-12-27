package io.github.uzair332g.rickmorty.domain.model

/** One page of a character search. [totalCount] is the number of matches on all pages. */
data class CharacterPage(val characters: List<Character>, val totalCount: Int, val nextPage: Int?)
