package com.example.rickmortykmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform