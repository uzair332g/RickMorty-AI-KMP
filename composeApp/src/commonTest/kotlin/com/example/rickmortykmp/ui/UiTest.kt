package com.example.rickmortykmp.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.serviceLoaderEnabled
import com.example.rickmortykmp.ui.theme.RickAndMortyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/** Runs the UI tests with Robolectric on Android. On desktop and iOS it's an empty class. */
expect abstract class PlatformUiTest()

/**
 * Base class for Compose UI tests. ViewModels run on an unconfined Main dispatcher, so the fake
 * repositories' results appear right away on every platform.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class UiTest : PlatformUiTest() {

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()
}

/** Shows [content] in the app theme, with an image loader that has no network so avatars are never downloaded. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.setAppContent(content: @Composable () -> Unit) = setContent {
    setSingletonImageLoaderFactory { context -> ImageLoader.Builder(context).serviceLoaderEnabled(false).build() }
    RickAndMortyTheme(content = content)
}
