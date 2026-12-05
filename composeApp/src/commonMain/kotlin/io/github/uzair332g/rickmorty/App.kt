package io.github.uzair332g.rickmorty

import androidx.compose.runtime.Composable
import io.github.uzair332g.rickmorty.ui.navigation.AppNavigation
import io.github.uzair332g.rickmorty.ui.theme.RickAndMortyTheme

@Composable
fun App() {
    RickAndMortyTheme {
        AppNavigation()
    }
}
