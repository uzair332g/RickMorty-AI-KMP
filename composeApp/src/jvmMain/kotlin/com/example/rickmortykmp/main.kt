package com.example.rickmortykmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "RickMortyKMP",
    ) {
        App()
    }
}