package com.example.rickmortykmp.presentation.viewmodel

import com.example.rickmortykmp.domain.model.Character
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.testCharacter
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
        repository.characterResult = Result.failure(RuntimeException("Not found"))
        val viewModel = createViewModel()

        viewModel.loadCharacter(1)
        advanceUntilIdle()

        assertEquals("Not found", assertIs<UIState.Error>(viewModel.uiState.value).message)
    }
}
