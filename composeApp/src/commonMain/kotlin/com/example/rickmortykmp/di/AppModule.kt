package com.example.rickmortykmp.di

import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.data.repository.DefaultEpisodeRepository
import com.example.rickmortykmp.domain.repository.EpisodeRepository
import com.example.rickmortykmp.domain.usecase.GetEpisodesUseCase
import com.example.rickmortykmp.presentation.viewmodel.EpisodeListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val dataModule = module {
    single { RickAndMortyApi(get()) }
    single<EpisodeRepository> { DefaultEpisodeRepository(get()) }
}

private val domainModule = module {
    factory { GetEpisodesUseCase(get()) }
}

private val presentationModule = module {
    viewModelOf(::EpisodeListViewModel)
}

fun appModules(): List<Module> = listOf(networkModule, dataModule, domainModule, presentationModule)
