package io.github.uzair332g.rickmorty.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.github.takahirom.roborazzi.DefaultDesktopComposePreviewTester
import com.github.takahirom.roborazzi.DesktopComposePreviewTester
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.ThresholdValidator

/**
 * Takes the desktop preview screenshots. Its name is set in composeApp/build.gradle.kts.
 *
 * Roborazzi only sets the theme for dark previews. Light ones follow the computer's own theme, so they came out
 * dark on a Mac in dark mode and light on CI. Here they start light, and dark previews still switch to dark.
 */
@OptIn(ExperimentalRoborazziApi::class)
class DesktopPreviewTester :
    DesktopComposePreviewTester by DefaultDesktopComposePreviewTester(capturer = LightByDefaultCapturer())

@OptIn(ExperimentalRoborazziApi::class)
private class LightByDefaultCapturer : DefaultDesktopComposePreviewTester.Capturer {

    private val defaultCapturer = DefaultDesktopComposePreviewTester.DefaultCapturer()

    @OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
    override fun ComposeUiTest.capture(parameter: DefaultDesktopComposePreviewTester.CaptureParameter) {
        val options = parameter.roborazziOptions
        val lightByDefault = parameter.copy(
            roborazziOptions = options.copy(
                compareOptions = options.compareOptions.copy(resultValidator = ThresholdValidator(CHANGE_THRESHOLD)),
            ),
            content = {
                CompositionLocalProvider(LocalSystemTheme provides SystemTheme.Light) { parameter.content() }
            },
        )
        with(defaultCapturer) { capture(lightByDefault) }
    }

    private companion object {
        // Text edges differ slightly between Macs, so up to 1% of the pixels may change.
        const val CHANGE_THRESHOLD = 0.01f
    }
}
