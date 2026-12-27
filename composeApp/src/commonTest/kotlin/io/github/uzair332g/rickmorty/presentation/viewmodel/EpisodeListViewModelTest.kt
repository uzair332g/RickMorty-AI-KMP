package io.github.uzair332g.rickmorty.presentation.viewmodel

import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.DataException
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodesUseCase
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.testEpisode
import io.github.uzair332g.rickmorty.presentation.model.EpisodeListData
import io.github.uzair332g.rickmorty.presentation.model.UIState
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

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodeListViewModelTest {

    private val repository = FakeEpisodeRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = EpisodeListViewModel(GetEpisodesUseCase(repository))

    @Test
    fun initShowsLoadingThenEpisodesGroupedBySortedSeason() = runTest {
        val s2 = testEpisode(id = 12, episodeCode = "S02E01")
        val s1a = testEpisode(id = 1, episodeCode = "S01E01")
        val s1b = testEpisode(id = 2, episodeCode = "S01E02")
        repository.episodesResult = Result.success(EpisodeResponse(listOf(s2, s1a, s1b)))
        repository.gate = CompletableDeferred()

        val viewModel = createViewModel()
        runCurrent()
        assertEquals(UIState.Loading(isRefreshing = false), viewModel.uiState.value)

        repository.gate!!.complete(Unit)
        advanceUntilIdle()

        val data = assertIs<UIState.Success<EpisodeListData>>(viewModel.uiState.value).data
        assertEquals(listOf(1, 2), data.episodesBySeason.keys.toList())
        assertEquals(listOf(s1a, s1b), data.episodesBySeason[1])
        assertEquals(listOf(s2), data.episodesBySeason[2])
    }

    @Test
    fun failureShowsTheDataError() = runTest {
        repository.episodesResult = Result.failure(DataException(DataError.NoConnection))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(UIState.Error(DataError.NoConnection), viewModel.uiState.value)
    }

    @Test
    fun refreshKeepsEpisodesVisibleAndReloads() = runTest {
        val old = testEpisode(id = 1)
        repository.episodesResult = Result.success(EpisodeResponse(listOf(old)))
        val viewModel = createViewModel()
        advanceUntilIdle()

        val new = testEpisode(id = 2)
        repository.episodesResult = Result.success(EpisodeResponse(listOf(new)))
        repository.gate = CompletableDeferred()
        viewModel.refresh()
        runCurrent()
        val refreshing = EpisodeListData(mapOf(1 to listOf(old)), isRefreshing = true)
        assertEquals(UIState.Success(refreshing), viewModel.uiState.value)

        repository.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(2, repository.getEpisodesCalls)
        assertEquals(UIState.Success(EpisodeListData(mapOf(1 to listOf(new)))), viewModel.uiState.value)
    }

    @Test
    fun failedRefreshKeepsEpisodesAndReportsTheErrorOnce() = runTest {
        val episode = testEpisode()
        repository.episodesResult = Result.success(EpisodeResponse(listOf(episode)))
        val viewModel = createViewModel()
        advanceUntilIdle()

        repository.episodesResult = Result.failure(DataException(DataError.NoConnection))
        viewModel.refresh()
        advanceUntilIdle()

        val loaded = EpisodeListData(mapOf(1 to listOf(episode)))
        assertEquals(UIState.Success(loaded.copy(refreshError = DataError.NoConnection)), viewModel.uiState.value)

        viewModel.onRefreshErrorShown()
        assertEquals(UIState.Success(loaded), viewModel.uiState.value)
    }

    @Test
    fun refreshWhileRefreshingIsIgnored() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        repository.gate = CompletableDeferred()
        viewModel.refresh()
        runCurrent()
        viewModel.refresh()
        runCurrent()
        repository.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(2, repository.getEpisodesCalls)
    }

    @Test
    fun refreshWhileLoadingIsIgnored() = runTest {
        repository.gate = CompletableDeferred()
        val viewModel = createViewModel()
        runCurrent()

        viewModel.refresh()
        runCurrent()
        repository.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, repository.getEpisodesCalls)
    }
}
