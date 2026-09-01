package com.example.rickmortykmp.presentation.viewmodel

import com.example.rickmortykmp.domain.usecase.GetEpisodeCharactersUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodeDetailUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.testCharacter
import com.example.rickmortykmp.fakes.testEpisode
import com.example.rickmortykmp.presentation.model.EpisodeDetailData
import com.example.rickmortykmp.presentation.model.UIState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeDetailViewModelTest {

    private val episodeRepository = FakeEpisodeRepository()
    private val characterRepository = FakeCharacterRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = EpisodeDetailViewModel(
        GetEpisodeDetailUseCase(episodeRepository),
        GetEpisodeCharactersUseCase(characterRepository)
    )

    @Test
    fun loadShowsLoadingThenEpisodeThenCharacters() = runTest {
        val episode = testEpisode(id = 7, characterIds = listOf(1, 2))
        val characters = listOf(testCharacter(1), testCharacter(2))
        episodeRepository.episodeResult = Result.success(episode)
        characterRepository.charactersResult = Result.success(characters)
        episodeRepository.gate = CompletableDeferred()
        characterRepository.gate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.loadEpisode(7)
        runCurrent()
        assertEquals(UIState.Loading(), viewModel.uiState.value)

        episodeRepository.gate!!.complete(Unit)
        runCurrent()
        assertEquals(
            UIState.Success(EpisodeDetailData(episode = episode, isLoadingCharacters = true)),
            viewModel.uiState.value
        )

        characterRepository.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(
            UIState.Success(EpisodeDetailData(episode = episode, characters = characters)),
            viewModel.uiState.value
        )
        assertEquals(listOf(7), episodeRepository.requestedEpisodeIds)
        assertEquals(listOf(listOf(1, 2)), characterRepository.requestedIdLists)
    }

    @Test
    fun episodeFailureShowsError() = runTest {
        episodeRepository.episodeResult = Result.failure(RuntimeException("Not found"))
        val viewModel = createViewModel()

        viewModel.loadEpisode(1)
        advanceUntilIdle()

        assertEquals("Not found", assertIs<UIState.Error>(viewModel.uiState.value).message)
        assertTrue(characterRepository.requestedIdLists.isEmpty())
    }

    @Test
    fun characterFailureKeepsEpisodeAndShowsCharactersError() = runTest {
        val episode = testEpisode()
        episodeRepository.episodeResult = Result.success(episode)
        characterRepository.charactersResult = Result.failure(RuntimeException("Timeout"))
        val viewModel = createViewModel()

        viewModel.loadEpisode(1)
        advanceUntilIdle()

        val data = assertIs<UIState.Success<EpisodeDetailData>>(viewModel.uiState.value).data
        assertEquals(episode, data.episode)
        assertNull(data.characters)
        assertEquals(false, data.isLoadingCharacters)
        assertEquals("Timeout", data.charactersError)
    }
}
