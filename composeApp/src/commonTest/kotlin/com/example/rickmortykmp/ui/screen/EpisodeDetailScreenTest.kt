package com.example.rickmortykmp.ui.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.rickmortykmp.domain.usecase.GetEpisodeCharactersUseCase
import com.example.rickmortykmp.domain.usecase.GetEpisodeDetailUseCase
import com.example.rickmortykmp.fakes.FakeCharacterRepository
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.testCharacter
import com.example.rickmortykmp.fakes.testEpisode
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.button_try_again
import com.example.rickmortykmp.generated.resources.content_description_back
import com.example.rickmortykmp.generated.resources.error_unable_load_episode
import com.example.rickmortykmp.generated.resources.label_aired
import com.example.rickmortykmp.generated.resources.label_status_count
import com.example.rickmortykmp.generated.resources.status_alive
import com.example.rickmortykmp.presentation.viewmodel.EpisodeDetailViewModel
import com.example.rickmortykmp.ui.UiTest
import com.example.rickmortykmp.ui.setAppContent
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EpisodeDetailScreenTest : UiTest() {

    private val episode = Result.success(testEpisode(id = 1, characterIds = listOf(1, 2)))
    private val episodes = FakeEpisodeRepository().apply { episodeResult = episode }
    private val characters = FakeCharacterRepository().apply {
        charactersResult = Result.success(listOf(testCharacter(1), testCharacter(2)))
    }

    private var clickedCharacterId: Int? = null
    private var backClicks = 0

    private fun ComposeUiTest.showScreen() {
        val viewModel = EpisodeDetailViewModel(GetEpisodeDetailUseCase(episodes), GetEpisodeCharactersUseCase(characters))
        setAppContent {
            EpisodeDetailScreen(
                episodeId = 1,
                onNavigateBack = { backClicks++ },
                onNavigateToEpisode = {},
                onCharacterClick = { clickedCharacterId = it },
                viewModel = viewModel
            )
        }
    }

    @Test
    fun showsEpisodeAndItsCharacters() = runComposeUiTest {
        showScreen()

        onNodeWithText("S01E01").assertIsDisplayed()
        onNodeWithText("Episode 1").assertIsDisplayed()
        onNodeWithText(getString(Res.string.label_aired, "December 2, 2013")).assertIsDisplayed()
        onNodeWithText(getString(Res.string.label_status_count, getString(Res.string.status_alive), 2)).assertIsDisplayed()
        onNodeWithText("Character 1").assertIsDisplayed()
        onNodeWithText("Character 2").assertIsDisplayed()
    }

    @Test
    fun clickingACharacterOpensIt() = runComposeUiTest {
        showScreen()

        onNodeWithText("Character 2").performClick()

        assertEquals(2, clickedCharacterId)
    }

    @Test
    fun backButtonGoesBack() = runComposeUiTest {
        showScreen()

        onNodeWithContentDescription(getString(Res.string.content_description_back)).performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun tryAgainAfterAnErrorLoadsTheEpisode() = runComposeUiTest {
        episodes.episodeResult = Result.failure(Exception("No connection"))
        showScreen()

        onNodeWithText(getString(Res.string.error_unable_load_episode)).assertIsDisplayed()

        episodes.episodeResult = episode
        onNodeWithText(getString(Res.string.button_try_again)).performClick()

        onNodeWithText("Episode 1").assertIsDisplayed()
    }
}
