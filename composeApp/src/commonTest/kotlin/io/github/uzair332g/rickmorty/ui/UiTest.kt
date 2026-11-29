package io.github.uzair332g.rickmorty.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.serviceLoaderEnabled
import io.github.uzair332g.rickmorty.ui.theme.RickAndMortyTheme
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
 * repositories' results appear right away on every platform. Images use a loader without network,
 * so avatars are never downloaded. It replaces any loader an earlier test created and is reset afterwards.
 */
@OptIn(ExperimentalCoroutinesApi::class, DelicateCoilApi::class)
abstract class UiTest : PlatformUiTest() {

    @BeforeTest
    fun setUpTestEnvironment() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        SingletonImageLoader.setUnsafe { context -> ImageLoader.Builder(context).serviceLoaderEnabled(false).build() }
    }

    @AfterTest
    fun resetTestEnvironment() {
        SingletonImageLoader.reset()
        Dispatchers.resetMain()
    }
}

/** Shows [content] in the app theme. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.setAppContent(content: @Composable () -> Unit) = setContent {
    RickAndMortyTheme(content = content)
}
