package io.github.uzair332g.rickmorty.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import io.github.takahirom.roborazzi.captureRoboImage
import io.github.uzair332g.rickmorty.ui.component.EmptyStateViewPreview
import io.github.uzair332g.rickmorty.ui.component.ErrorStateViewPreview
import io.github.uzair332g.rickmorty.ui.component.LoadingStateViewPreview
import io.github.uzair332g.rickmorty.ui.screen.CharacterDetailScreenPreview
import io.github.uzair332g.rickmorty.ui.screen.ChatScreenEmptyPreview
import io.github.uzair332g.rickmorty.ui.screen.ChatScreenPreview
import io.github.uzair332g.rickmorty.ui.screen.EpisodeDetailScreenPreview
import io.github.uzair332g.rickmorty.ui.screen.EpisodeListScreenPreview
import kotlin.test.Test

/**
 * iOS can't scan @Preview functions like the Android and desktop tests do, so each preview is listed here.
 * Add new previews to this class too.
 */
class PreviewScreenshotTest {

    @Test fun loadingStateView() = capture("StateViews.LoadingStateViewPreview") { LoadingStateViewPreview() }

    @Test fun errorStateView() = capture("StateViews.ErrorStateViewPreview") { ErrorStateViewPreview() }

    @Test fun emptyStateView() = capture("StateViews.EmptyStateViewPreview") { EmptyStateViewPreview() }

    @Test fun characterDetail() = capture("CharacterDetailScreen.CharacterDetailScreenPreview") {
        CharacterDetailScreenPreview()
    }

    @Test fun chat() = capture("ChatScreen.ChatScreenPreview") { ChatScreenPreview() }

    @Test fun chatEmpty() = capture("ChatScreen.ChatScreenEmptyPreview") { ChatScreenEmptyPreview() }

    @Test fun episodeDetail() = capture("EpisodeDetailScreen.EpisodeDetailScreenPreview") {
        EpisodeDetailScreenPreview()
    }

    @Test fun episodeList() = capture("EpisodeListScreen.EpisodeListScreenPreview") { EpisodeListScreenPreview() }

    /**
     * Captures [preview] in light and dark on an iPhone 15 screen,
     * like @PreviewLightDark does on Android and desktop.
     */
    @OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class, ExperimentalRoborazziApi::class)
    private fun capture(name: String, preview: @Composable () -> Unit) =
        runSkikoComposeUiTest(size = Size(393f * SCALE, 852f * SCALE), density = Density(SCALE)) {
            var theme by mutableStateOf(SystemTheme.Light)
            setContent {
                CompositionLocalProvider(LocalSystemTheme provides theme) { preview() }
            }
            for ((systemTheme, suffix) in listOf(SystemTheme.Light to "Light", SystemTheme.Dark to "Dark")) {
                theme = systemTheme
                waitForIdle()
                onRoot().captureRoboImage(
                    this,
                    filePath = "$name.$suffix.png",
                    roborazziOptions = RoborazziOptions(
                        compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
                    ),
                )
            }
        }

    private companion object {
        const val SCALE = 3f
    }
}
