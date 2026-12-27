package io.github.uzair332g.rickmorty.ui.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import io.github.uzair332g.rickmorty.domain.model.DataError
import io.github.uzair332g.rickmorty.domain.model.DataException
import io.github.uzair332g.rickmorty.domain.model.EpisodeResponse
import io.github.uzair332g.rickmorty.domain.usecase.GetEpisodesUseCase
import io.github.uzair332g.rickmorty.fakes.FakeEpisodeRepository
import io.github.uzair332g.rickmorty.fakes.testEpisode
import io.github.uzair332g.rickmorty.generated.resources.Res
import io.github.uzair332g.rickmorty.generated.resources.button_try_again
import io.github.uzair332g.rickmorty.generated.resources.chat_title
import io.github.uzair332g.rickmorty.generated.resources.content_description_loading
import io.github.uzair332g.rickmorty.generated.resources.empty_no_episodes_found
import io.github.uzair332g.rickmorty.generated.resources.episodes_count
import io.github.uzair332g.rickmorty.generated.resources.error_no_connection
import io.github.uzair332g.rickmorty.generated.resources.error_unable_load_episodes
import io.github.uzair332g.rickmorty.generated.resources.label_episodes_seasons
import io.github.uzair332g.rickmorty.generated.resources.season_title
import io.github.uzair332g.rickmorty.generated.resources.seasons_count
import io.github.uzair332g.rickmorty.presentation.viewmodel.EpisodeListViewModel
import io.github.uzair332g.rickmorty.ui.UiTest
import io.github.uzair332g.rickmorty.ui.setAppContent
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
                testEpisode(id = 12, episodeCode = "S02E01"),
            ),
        ),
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
                viewModel = viewModel,
            )
        }
    }

    @Test
    fun showsEpisodesGroupedBySeason() = runComposeUiTest {
        showScreen()

        val summary = getString(
            Res.string.label_episodes_seasons,
            getPluralString(Res.plurals.episodes_count, 3, 3),
            getPluralString(Res.plurals.seasons_count, 2, 2),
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
    fun failedPullToRefreshKeepsEpisodesAndShowsAMessage() = runComposeUiTest {
        showScreen()

        repository.episodesResult = Result.failure(DataException(DataError.NoConnection))
        // The season title is outside the season's own row, so this matches only the whole list.
        val seasonTitle = hasText(getString(Res.string.season_title, 1))
        onNode(hasScrollToIndexAction() and hasAnyDescendant(seasonTitle)).performTouchInput { swipeDown() }

        onNodeWithText(getString(Res.string.error_no_connection)).assertIsDisplayed()
        onNodeWithText("Episode 1").assertIsDisplayed()
        assertEquals(2, repository.getEpisodesCalls)
    }

    @Test
    fun tryAgainAfterAnErrorLoadsEpisodes() = runComposeUiTest {
        repository.episodesResult = Result.failure(DataException(DataError.NoConnection))
        showScreen()

        onNodeWithText(getString(Res.string.error_unable_load_episodes)).assertIsDisplayed()
        onNodeWithText(getString(Res.string.error_no_connection)).assertIsDisplayed()

        repository.episodesResult = episodes
        onNodeWithText(getString(Res.string.button_try_again)).performClick()

        onNodeWithText("Episode 1").assertIsDisplayed()
    }
}
