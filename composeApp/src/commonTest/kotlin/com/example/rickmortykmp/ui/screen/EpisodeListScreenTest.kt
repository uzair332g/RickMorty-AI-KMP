package com.example.rickmortykmp.ui.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.rickmortykmp.domain.model.EpisodeResponse
import com.example.rickmortykmp.domain.usecase.GetEpisodesUseCase
import com.example.rickmortykmp.fakes.FakeEpisodeRepository
import com.example.rickmortykmp.fakes.testEpisode
import com.example.rickmortykmp.generated.resources.Res
import com.example.rickmortykmp.generated.resources.button_try_again
import com.example.rickmortykmp.generated.resources.chat_title
import com.example.rickmortykmp.generated.resources.content_description_loading
import com.example.rickmortykmp.generated.resources.empty_no_episodes_found
import com.example.rickmortykmp.generated.resources.episodes_count
import com.example.rickmortykmp.generated.resources.error_unable_load_episodes
import com.example.rickmortykmp.generated.resources.label_episodes_seasons
import com.example.rickmortykmp.generated.resources.season_title
import com.example.rickmortykmp.generated.resources.seasons_count
import com.example.rickmortykmp.presentation.viewmodel.EpisodeListViewModel
import com.example.rickmortykmp.ui.UiTest
import com.example.rickmortykmp.ui.setAppContent
import kotlinx.coroutines.CompletableDeferred
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EpisodeListScreenTest : UiTest() {

    private val episodes = Result.success(
        EpisodeResponse(
            listOf(
                testEpisode(id = 1, episodeCode = "S01E01"),
                testEpisode(id = 2, episodeCode = "S01E02"),
                testEpisode(id = 12, episodeCode = "S02E01")
            )
        )
    )
    private val repository = FakeEpisodeRepository().apply { episodesResult = episodes }

    private var clickedEpisodeId: Int? = null
    private var askClicks = 0

    private fun ComposeUiTest.showScreen() {
        val viewModel = EpisodeListViewModel(GetEpisodesUseCase(repository))
        setAppContent {
            EpisodeListScreen(
                onEpisodeClick = { clickedEpisodeId = it },
                onAskClick = { askClicks++ },
                viewModel = viewModel
            )
        }
    }

    @Test
    fun showsEpisodesGroupedBySeason() = runComposeUiTest {
        showScreen()

        val summary = getString(
            Res.string.label_episodes_seasons,
            getPluralString(Res.plurals.episodes_count, 3, 3),
            getPluralString(Res.plurals.seasons_count, 2, 2)
        )
        onNodeWithText(summary).assertIsDisplayed()
        onNodeWithText(getString(Res.string.season_title, 1)).assertIsDisplayed()
        onNodeWithText(getString(Res.string.season_title, 2)).assertIsDisplayed()
        onNodeWithText("S01E02").assertIsDisplayed()
        onNodeWithText("S02E01").assertIsDisplayed()
    }

    @Test
    fun clickingAnEpisodeOpensIt() = runComposeUiTest {
        showScreen()

        onNodeWithText("Episode 2").performClick()

        assertEquals(2, clickedEpisodeId)
    }

    @Test
    fun askButtonOpensChat() = runComposeUiTest {
        showScreen()

        onNodeWithContentDescription(getString(Res.string.chat_title)).performClick()

        assertEquals(1, askClicks)
    }

    @Test
    fun showsLoaderWhileEpisodesLoad() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        showScreen()

        onNodeWithContentDescription(getString(Res.string.content_description_loading)).assertIsDisplayed()

        gate.complete(Unit)
        onNodeWithContentDescription(getString(Res.string.content_description_loading)).assertDoesNotExist()
        onNodeWithText("Episode 1").assertIsDisplayed()
    }

    @Test
    fun noEpisodesShowsEmptyMessage() = runComposeUiTest {
        repository.episodesResult = Result.success(EpisodeResponse(emptyList()))
        showScreen()

        onNodeWithText(getString(Res.string.empty_no_episodes_found)).assertIsDisplayed()
    }

    @Test
    fun tryAgainAfterAnErrorLoadsEpisodes() = runComposeUiTest {
        repository.episodesResult = Result.failure(Exception("No connection"))
        showScreen()

        onNodeWithText(getString(Res.string.error_unable_load_episodes)).assertIsDisplayed()
        onNodeWithText("No connection").assertIsDisplayed()

        repository.episodesResult = episodes
        onNodeWithText(getString(Res.string.button_try_again)).performClick()

        onNodeWithText("Episode 1").assertIsDisplayed()
    }
}
