package io.github.uzair332g.rickmorty.presentation.viewmodel

import io.github.uzair332g.rickmorty.domain.model.Character
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.DataException
import io.github.uzair332g.rickmorty.domain.usecase.GetCharacterDetailUseCase
import io.github.uzair332g.rickmorty.fakes.FakeCharacterRepository
import io.github.uzair332g.rickmorty.fakes.testCharacter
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
class CharacterDetailViewModelTest {

    private val repository = FakeCharacterRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = CharacterDetailViewModel(GetCharacterDetailUseCase(repository))

    @Test
    fun loadShowsLoadingThenCharacter() = runTest {
        val character = testCharacter(id = 1)
        repository.characterResult = Result.success(character)
        repository.gate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.loadCharacter(1)
        runCurrent()
        assertEquals(UIState.Loading(), viewModel.uiState.value)

        repository.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(character, assertIs<UIState.Success<Character>>(viewModel.uiState.value).data)
    }

    @Test
    fun failureShowsError() = runTest {
        repository.characterResult = Result.failure(DataException(DataError.NotFound))
        val viewModel = createViewModel()

        viewModel.loadCharacter(1)
        advanceUntilIdle()

        assertEquals(UIState.Error(DataError.NotFound), viewModel.uiState.value)
    }
}
