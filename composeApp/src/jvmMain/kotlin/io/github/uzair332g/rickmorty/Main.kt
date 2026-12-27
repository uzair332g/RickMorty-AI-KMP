package io.github.uzair332g.rickmorty

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.uzair332g.rickmorty.di.initKoin

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Rick & Morty AI",
        ) {
            App()
        }
    }
}
