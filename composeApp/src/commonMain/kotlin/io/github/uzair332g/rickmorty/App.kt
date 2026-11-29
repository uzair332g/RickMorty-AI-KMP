package io.github.uzair332g.rickmorty

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.uzair332g.rickmorty.ui.navigation.AppNavigation
import io.github.uzair332g.rickmorty.ui.theme.RickAndMortyTheme

@Composable
@Preview
fun App() {
    RickAndMortyTheme {
        AppNavigation()
    }
}