package com.example.rickmortykmp.di

import com.example.rickmortykmp.data.remote.RickAndMortyApi
import com.example.rickmortykmp.data.repository.DefaultCharacterRepository
import com.example.rickmortykmp.data.repository.DefaultEpisodeRepository
import com.example.rickmortykmp.data.repository.DefaultLocationRepository
import com.example.rickmortykmp.domain.repository.CharacterRepository
import com.example.rickmortykmp.domain.repository.EpisodeRepository
import com.example.rickmortykmp.domain.repository.LocationRepository
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.domain.usecase.GetCharactersByIdsUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodeCharactersUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodeDetailUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodesUseCase
import com.example.rickmortykmp.domain.usecase.SearchCharactersUseCase
import com.example.rickmortykmp.domain.usecase.SearchEpisodesUseCase
import com.example.rickmortykmp.domain.usecase.SearchLocationsUseCase
import com.example.rickmortykmp.presentation.viewmodel.CharacterDetailViewModel
import com.example.rickmortykmp.presentation.viewmodel.ChatViewModel
import com.example.rickmortykmp.presentation.viewmodel.EpisodeDetailViewModel
import com.example.rickmortykmp.presentation.viewmodel.EpisodeListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val dataModule = module {
    single { RickAndMortyApi(get()) }
    single<EpisodeRepository> { DefaultEpisodeRepository(get()) }
    single<CharacterRepository> { DefaultCharacterRepository(get()) }
    single<LocationRepository> { DefaultLocationRepository(get()) }
}

private val domainModule = module {
    factory { GetEpisodesUseCase(get()) }
    factory { GetEpisodeDetailUseCase(get()) }
    factory { GetEpisodeCharactersUseCase(get()) }
    factory { SearchCharactersUseCase(get()) }
    factory { SearchLocationsUseCase(get()) }
    factory { SearchEpisodesUseCase(get()) }
    factory { GetCharacterDetailUseCase(get()) }
    factory { GetCharactersByIdsUseCase(get()) }
}

private val presentationModule = module {
    viewModelOf(::EpisodeListViewModel)
    viewModelOf(::EpisodeDetailViewModel)
    viewModelOf(::CharacterDetailViewModel)
    viewModelOf(::ChatViewModel)
}

fun appModules(): List<Module> = listOf(networkModule, dataModule, domainModule, aiModule, presentationModule)
