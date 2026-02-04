package com.example.rickmortykmp.domain.model

data class Location(
    val name: String,
    val url: String
) {
    val displayName: String get() = name.ifEmpty { "Unknown" }
}

