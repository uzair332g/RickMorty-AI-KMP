package io.github.uzair332g.rickmorty

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform