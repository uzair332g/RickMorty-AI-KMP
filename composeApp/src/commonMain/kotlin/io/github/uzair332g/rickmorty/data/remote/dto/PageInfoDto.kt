package io.github.uzair332g.rickmorty.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PageInfoDto(val count: Int = 0, val next: String? = null, val prev: String? = null)
