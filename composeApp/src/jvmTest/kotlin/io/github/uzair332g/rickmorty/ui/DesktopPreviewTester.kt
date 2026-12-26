package io.github.uzair332g.rickmorty.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.DefaultDesktopComposePreviewTester
import com.github.takahirom.roborazzi.DesktopComposePreviewTester
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.ThresholdValidator
import com.github.takahirom.roborazzi.advanceMainClockFor
import io.github.takahirom.roborazzi.captureRoboImage

@OptIn(ExperimentalRoborazziApi::class, ExperimentalTestApi::class, InternalComposeUiApi::class)
class DesktopPreviewTester : DesktopComposePreviewTester by DefaultDesktopComposePreviewTester(
    capturer = DefaultDesktopComposePreviewTester.Capturer { parameter ->
        setContent {
            CompositionLocalProvider(LocalSystemTheme provides SystemTheme.Light) {
                parameter.content()
            }
        }
        advanceMainClockFor(parameter)
        onRoot().captureRoboImage(
            filePath = parameter.filePath,
            roborazziOptions = parameter.roborazziOptions.copy(
                compareOptions = parameter.roborazziOptions.compareOptions.copy(
                    resultValidator = ThresholdValidator(0.0025f),
                ),
            ),
        )
    },
)
