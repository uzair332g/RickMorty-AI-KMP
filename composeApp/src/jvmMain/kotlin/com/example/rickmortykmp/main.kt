package com.example.rickmortykmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.rickmortykmp.di.initKoin

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "RickMortyKMP",
        ) {
            App()
        }
    }
}
