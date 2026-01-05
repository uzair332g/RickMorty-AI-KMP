package com.example.rickmortykmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.rickmortykmp.ui.navigation.AppNavigation
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme

@Composable
@Preview
fun App() {
    RickAndMortyTheme {
        AppNavigation()
    }
}