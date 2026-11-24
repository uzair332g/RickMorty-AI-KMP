package com.example.rickmortykmp.ui.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.rickmortykmp.domain.usecase.GetCharacterDetailUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.testCharacter
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.button_try_again
import com.example.rickmortykmp.generated.resources.content_description_back
import com.example.rickmortykmp.generated.resources.error_unable_load_character
import com.example.rickmortykmp.generated.resources.label_last_known_location
import com.example.rickmortykmp.generated.resources.label_origin_title
import com.example.rickmortykmp.generated.resources.label_species_gender
import com.example.rickmortykmp.presentation.viewmodel.CharacterDetailViewModel
import com.example.rickmortykmp.ui.UiTest
import com.example.rickmortykmp.ui.setAppContent
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CharacterDetailScreenTest : UiTest() {

    private val character = Result.success(testCharacter(7))
    private val repository = FakeCharacterRepository().apply { characterResult = character }

    private var backClicks = 0

    private fun ComposeUiTest.showScreen() {
        val viewModel = CharacterDetailViewModel(GetCharacterDetailUseCase(repository))
        setAppContent {
            CharacterDetailScreen(characterId = 7, onNavigateBack = { backClicks++ }, viewModel = viewModel)
        }
    }

    @Test
    fun showsCharacterDetails() = runComposeUiTest {
        showScreen()

        onNodeWithText("Character 7").assertIsDisplayed()
        onNodeWithText(getString(Res.string.label_species_gender, "Human", "Male")).assertIsDisplayed()
        onNodeWithText(getString(Res.string.label_origin_title)).assertIsDisplayed()
        onNodeWithText(getString(Res.string.label_last_known_location)).assertIsDisplayed()
    }

    @Test
    fun backButtonGoesBack() = runComposeUiTest {
        showScreen()

        onNodeWithContentDescription(getString(Res.string.content_description_back)).performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun tryAgainAfterAnErrorLoadsTheCharacter() = runComposeUiTest {
        repository.characterResult = Result.failure(Exception("No connection"))
        showScreen()

        onNodeWithText(getString(Res.string.error_unable_load_character)).assertIsDisplayed()

        repository.characterResult = character
        onNodeWithText(getString(Res.string.button_try_again)).performClick()

        onNodeWithText("Character 7").assertIsDisplayed()
    }
}
