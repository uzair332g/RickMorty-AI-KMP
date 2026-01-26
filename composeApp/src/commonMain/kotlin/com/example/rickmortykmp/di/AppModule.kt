package com.example.rickmortykmp.di

import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.data.repository.DefaultEpisodeRepository
import com.example.rickmortykmp.domain.repository.EpisodeRepository
import org.koin.core.module.Module
import org.koin.dsl.module

private val dataModule = module {
    single { RickAndMortyApi(get()) }
    single<EpisodeRepository> { DefaultEpisodeRepository(get()) }
}

fun appModules(): List<Module> = listOf(networkModule, dataModule)
