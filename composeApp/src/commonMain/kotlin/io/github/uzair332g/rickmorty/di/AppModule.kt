package io.github.uzair332g.rickmorty.di

import io.github.uzair332g.rickmorty.data.remote.RickAndMortyApi
import io.github.uzair332g.rickmorty.data.repository.DefaultCharacterRepository
import io.github.uzair332g.rickmorty.data.repository.DefaultEpisodeRepository
import io.github.uzair332g.rickmorty.data.repository.DefaultLocationRepository
import io.github.uzair332g.rickmorty.domain.repository.CharacterRepository
import io.github.uzair332g.rickmorty.domain.repository.EpisodeRepository
import io.github.uzair332g.rickmorty.domain.repository.LocationRepository
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetCharactersByIdsUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodeCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodeDetailUseCase
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchCharactersUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchEpisodesUseCase
import io.github.uzair332g.rickmorty.domain.usecase.SearchLocationsUseCase
import io.github.uzair332g.rickmorty.presentation.viewmodel.CharacterDetailViewModel
import io.github.uzair332g.rickmorty.presentation.viewmodel.ChatViewModel
import io.github.uzair332g.rickmorty.presentation.viewmodel.EpisodeDetailViewModel
import io.github.uzair332g.rickmorty.presentation.viewmodel.EpisodeListViewModel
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
