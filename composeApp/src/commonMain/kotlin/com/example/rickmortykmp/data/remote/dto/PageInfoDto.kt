package com.example.rickmortykmp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PageInfoDto(
    val next: String? = null,
    val prev: String? = null
)
